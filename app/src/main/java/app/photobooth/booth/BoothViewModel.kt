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
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/** Runs a guest's session: Home → Countdown → Capturing → Preview → Printing → Home. */
class BoothViewModel<Photo : Any, Sheet : Any>(
    private val camera: PhotoCamera<Photo>,
    private val composer: SheetComposer<Photo, Sheet>,
    private val storage: PhotoStorage<Photo, Sheet>,
    private val printer: PhotoPrinter<Sheet>,
    private val clock: BoothClock,
    private val countdownSeconds: Int = 3,
) : ViewModel() {

    private val _state = MutableStateFlow<BoothState<Sheet>>(BoothState.Home)
    val state: StateFlow<BoothState<Sheet>> = _state.asStateFlow()

    /** The current session's original photo, saved next to its sheet. */
    private var original: Photo? = null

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
            val photo = attempt(ErrorReason.Camera) { camera.takePhoto() } ?: return@launch
            val sheet = attempt(ErrorReason.Sheet) { composer.compose(photo) } ?: return@launch
            original = photo
            _state.value = BoothState.Preview(sheet)
        }
    }

    /** The guest tapped "Print" on the preview. */
    fun print() {
        val preview = _state.value as? BoothState.Preview ?: return
        val photo = original ?: return
        _state.value = BoothState.Printing
        viewModelScope.launch {
            attempt(ErrorReason.Sheet) { storage.save(photo, preview.sheet) } ?: return@launch
            // If printing fails the sheet is already saved: the guest sees that the operator
            // will hand it over, for as long as the pickup message, and the booth goes on.
            attempt(ErrorReason.Print) { printer.print(preview.sheet) }
            clock.wait(PICKUP_MESSAGE_DURATION)
            _state.value = BoothState.Home
        }
    }

    /** The camera preview reported that the camera stopped working. */
    fun cameraFailed() {
        val state = _state.value
        val cameraInUse = state == BoothState.Home || state is BoothState.Countdown || state == BoothState.Capturing
        if (!cameraInUse) return
        sessionJob?.cancel()
        _state.value = BoothState.Error(ErrorReason.Camera)
    }

    /** The guest tapped the button on the error message. */
    fun dismissError() {
        if (_state.value is BoothState.Error) _state.value = BoothState.Home
    }

    /**
     * Runs [step]; if it throws, logs it, shows a friendly [reason] instead of crashing in
     * front of the guests, and returns null.
     */
    private suspend fun <T : Any> attempt(reason: ErrorReason, step: suspend () -> T): T? = try {
        step()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Session step failed: $reason", e)
        _state.value = BoothState.Error(reason)
        null
    }

    private companion object {
        const val TAG = "BoothViewModel"

        /** How long "Pick up your photo" stays on screen. */
        val PICKUP_MESSAGE_DURATION = 5.seconds
    }
}
