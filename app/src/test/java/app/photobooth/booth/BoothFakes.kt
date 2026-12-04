package app.photobooth.booth

import app.photobooth.camera.PhotoCamera
import app.photobooth.composer.SheetComposer
import app.photobooth.printing.PhotoPrinter
import app.photobooth.storage.PhotoStorage
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlin.time.Duration

/** Time only moves when the test calls [advance]: each call ends one pending wait. */
class FakeClock : BoothClock {
    private val ticks = Channel<Unit>(Channel.UNLIMITED)
    val waits = mutableListOf<Duration>()

    override suspend fun wait(duration: Duration) {
        waits += duration
        ticks.receive()
    }

    fun advance() {
        ticks.trySend(Unit)
    }
}

/** The shutter only fires when the test calls [deliver] or [fail]. */
class FakeCamera : PhotoCamera<String> {
    private val shots = Channel<Result<String>>(Channel.UNLIMITED)

    override suspend fun takePhoto(): String = shots.receive().getOrThrow()

    fun deliver(photo: String) {
        shots.trySend(Result.success(photo))
    }

    fun fail() {
        shots.trySend(Result.failure(IllegalStateException("Camera disconnected")))
    }
}

/** Wraps the photo so tests can tell which photo a sheet came from. */
class FakeComposer : SheetComposer<String, String> {
    override suspend fun compose(photo: String) = "sheet[$photo]"
}

/** [journal] records saves and prints in the order they happened, shared by both fakes. */
class FakeStorage(private val journal: MutableList<String>) : PhotoStorage<String, String> {
    override suspend fun save(original: String, sheet: String) {
        journal += "saved $original + $sheet"
    }
}

class FakePrinter(private val journal: MutableList<String>) : PhotoPrinter<String> {
    var failing = false

    /** The printer (or its dialog) never reports back. */
    var hangs = false

    override suspend fun print(sheet: String, copies: Int) {
        if (failing) throw IllegalStateException("Printer out of paper")
        if (hangs) awaitCancellation()
        journal += if (copies == 1) "printed $sheet" else "printed $sheet x$copies"
    }
}
