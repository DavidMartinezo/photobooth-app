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
    /** Where failures are reported for the developer; tests pass their own. */
    private val logError: (String, Throwable) -> Unit = { message, error -> Log.e(TAG, message, error) },
) : ViewModel() {

    private val _state = MutableStateFlow<BoothState<OriginalPhoto, Sheet>>(BoothState.Home)
    val state: StateFlow<BoothState<OriginalPhoto, Sheet>> = _state.asStateFlow()

    /** Countdown and capture of the current session, cancelled if the camera fails meanwhile. */
    private var sessionJob: Job? = null

    /** The guest tapped "Take your photo". */
    fun startSession() {
        if (_state.value != BoothState.Home) return
        sessionJob = viewModelScope.launch {
            for (second in countdownSeconds downTo 1) {
                _state.value = BoothState.Countdown(second)
                clock.wait(1.seconds)
            }
            _state.value = BoothState.Capturing
            val original = attempt(ErrorReason.Camera) { camera.takePhoto() } ?: return@launch
            val sheet = attempt(ErrorReason.Sheet) { composer.compose(original) } ?: return@launch
            _state.value = BoothState.Preview(original, sheet)
        }
    }

    /** The guest tapped "Print" on the preview. */
    fun print() {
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
     * Prints [sheet], but never waits longer than [PRINT_TIMEOUT]: if the printer (or its
     * dialog) never reports back, the booth must not stay stuck in front of the guests.
     */
    private suspend fun printWithTimeout(sheet: Sheet) = coroutineScope {
        val printing = async { printer.print(sheet) }
        val timeout = launch { clock.wait(PRINT_TIMEOUT) }
        val printed = select {
            printing.onAwait { true }
            timeout.onJoin { false }
        }
        printing.cancel()
        timeout.cancel()
        if (!printed) throw PrintTimeoutException()
    }

    private class PrintTimeoutException : Exception("The printer did not answer in $PRINT_TIMEOUT")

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

        /** How long "Pick up your photo" stays on screen. */
        val PICKUP_MESSAGE_DURATION = 5.seconds

        /** Long enough for someone to go through Android's print dialog. */
        val PRINT_TIMEOUT = 2.minutes
    }
}
