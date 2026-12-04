package app.photobooth.booth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.photobooth.camera.PhotoCamera
import app.photobooth.composer.SheetComposer
import app.photobooth.printing.PhotoPrinter
import app.photobooth.storage.PhotoStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Runs a guest's session: Home → Countdown → Capturing → Preview → Printing → Home.
 *
 * Generic over the image types so the whole flow can be tested on the JVM with fakes.
 */
class BoothViewModel<OriginalPhoto : Any, Sheet : Any>(
    private val camera: PhotoCamera<OriginalPhoto>,
    private val composer: SheetComposer<OriginalPhoto, Sheet>,
    private val storage: PhotoStorage<OriginalPhoto, Sheet>,
    private val printer: PhotoPrinter<Sheet>,
    private val clock: BoothClock,
    /** Time for the group to step back and pose; operators will set it per event later. */
    private val countdownSeconds: Int = 7,
    /** Copies printed of each sheet (1 or 2); operators will set it per event later. */
    copiesPerSession: Int = 1,
    /** Where failures are reported for the developer; tests pass their own. */
    private val logError: (String, Throwable) -> Unit = { message, error -> Log.e(TAG, message, error) },
) : ViewModel() {

    /** A wrong setting must never mean a guest gets no photo (0) or a pile of them. */
    private val copiesPerSession = copiesPerSession.coerceIn(1, 2)

    private val _state = MutableStateFlow<BoothState<OriginalPhoto, Sheet>>(BoothState.Home)
    val state: StateFlow<BoothState<OriginalPhoto, Sheet>> = _state.asStateFlow()

    /**
     * Countdown, capture and preview of the current session; cancelled if the camera fails,
     * the guest retakes or prints before the preview prints itself.
     */
    private var sessionJob: Job? = null

    /** Each session gets a single retake. */
    private var retakeUsed = false

    /** The guest tapped "Take your photo". */
    fun startSession() {
        if (_state.value != BoothState.Home) return
        retakeUsed = false
        takeAndPreview()
    }

    /** The guest tapped "Retake" on the preview: the photo is discarded and taken again. */
    fun retake() {
        val preview = _state.value as? BoothState.Preview ?: return
        if (!preview.canRetake) return
        sessionJob?.cancel()
        retakeUsed = true
        takeAndPreview()
    }

    private fun takeAndPreview() {
        sessionJob = viewModelScope.launch {
            countDown(countdownSeconds) { BoothState.Countdown(it) }
            _state.value = BoothState.Capturing
            val original = attempt(ErrorReason.Camera) { camera.takePhoto() } ?: return@launch
            val sheet = attempt(ErrorReason.Sheet) { composer.compose(original) } ?: return@launch
            countDown(AUTO_PRINT_SECONDS) { BoothState.Preview(original, sheet, it, canRetake = !retakeUsed) }
            printPreviewedSheet()
        }
    }

    /** Shows [stateFor] each second left, from [seconds] down to 1. */
    private suspend fun countDown(seconds: Int, stateFor: (secondsLeft: Int) -> BoothState<OriginalPhoto, Sheet>) {
        for (second in seconds downTo 1) {
            _state.value = stateFor(second)
            clock.wait(1.seconds)
        }
    }

    /** The guest tapped "Print" on the preview instead of waiting for it to print itself. */
    fun print() {
        if (_state.value !is BoothState.Preview) return
        sessionJob?.cancel()
        printPreviewedSheet()
    }

    private fun printPreviewedSheet() {
        val preview = _state.value as? BoothState.Preview ?: return
        _state.value = BoothState.Printing
        viewModelScope.launch {
            attempt(ErrorReason.Sheet) { storage.save(preview.original, preview.sheet) } ?: return@launch
            // If printing fails the sheet is already saved: the guest sees that the operator
            // will hand it over, for as long as the pickup message, and the booth goes on.
            attempt(ErrorReason.Print) { printWithTimeout(preview.sheet) }
            clock.wait(PICKUP_MESSAGE_DURATION)
            _state.value = BoothState.Home
        }
    }

    /**
     * Prints the session's copies of [sheet], but never waits longer than [PRINT_TIMEOUT] per
     * copy: if the printer (or its dialog) never reports back, the booth must not stay stuck
     * in front of the guests.
     */
    private suspend fun printWithTimeout(sheet: Sheet) = coroutineScope {
        val printing = async { printer.print(sheet, copiesPerSession) }
        val timeout = launch { clock.wait(PRINT_TIMEOUT * copiesPerSession) }
        val printed = select {
            printing.onAwait { true }
            timeout.onJoin { false }
        }
        printing.cancel()
        timeout.cancel()
        if (!printed) throw PrintTimeoutException()
    }

    private class PrintTimeoutException : Exception("The printer did not answer in time")

    /** The camera preview reported that the camera stopped working. */
    fun cameraFailed() {
        if (!_state.value.showsCamera) return
        sessionJob?.cancel()
        _state.value = BoothState.Error(ErrorReason.Camera)
    }

    /** The guest tapped the button on the error message. */
    fun dismissError() {
        if (_state.value is BoothState.Error) _state.value = BoothState.Home
    }

    /**
     * Runs [step]; if it fails, logs it, shows a friendly [reason] instead of crashing in
     * front of the guests, and returns null. Running out of memory (full resolution
     * bitmaps) counts as a failure too.
     */
    private suspend fun <T : Any> attempt(reason: ErrorReason, step: suspend () -> T): T? = try {
        step()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        fail(reason, e)
    } catch (e: OutOfMemoryError) {
        fail(reason, e)
    }

    private fun fail(reason: ErrorReason, error: Throwable): Nothing? {
        logError("Session step failed: $reason", error)
        _state.value = BoothState.Error(reason)
        return null
    }

    private companion object {
        const val TAG = "BoothViewModel"

        /** The preview prints itself after this long, so the booth never waits on a guest. */
        const val AUTO_PRINT_SECONDS = 15

        /** How long "Pick up your photo" stays on screen. */
        val PICKUP_MESSAGE_DURATION = 5.seconds

        /** Long enough for someone to go through Android's print dialog. */
        val PRINT_TIMEOUT = 2.minutes
    }
}
