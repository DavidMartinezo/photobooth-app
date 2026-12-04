package app.photobooth.booth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class BoothViewModelTest {

    private val clock = FakeClock()
    private val camera = FakeCamera()
    private val journal = mutableListOf<String>()
    private val printer = FakePrinter(journal)
    private lateinit var booth: BoothViewModel<String, String>

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        booth = newBooth(copiesPerSession = 1)
    }

    private fun newBooth(copiesPerSession: Int) = BoothViewModel(
        camera = camera,
        composer = FakeComposer(),
        storage = FakeStorage(journal),
        printer = printer,
        clock = clock,
        copiesPerSession = copiesPerSession,
        logError = { _, _ -> },
    )

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val state get() = booth.state.value

    @Test
    fun `starting a session counts down from 7, one second at a time, and then takes the photo`() {
        assertEquals(BoothState.Home, state)

        booth.startSession()
        for (second in listOf(7, 6, 5, 4, 3, 2, 1)) {
            assertEquals(BoothState.Countdown(second), state)
            clock.advance()
        }
        assertEquals(BoothState.Capturing, state)
        assertEquals(List(7) { 1.seconds }, clock.waits)
    }

    /** Starts a session and lets the whole countdown run: the camera is about to shoot. */
    private fun countDown() {
        booth.startSession()
        repeat(7) { clock.advance() }
    }

    private fun takePhoto(photo: String) {
        countDown()
        camera.deliver(photo)
    }

    @Test
    fun `the photo taken is shown composed into a sheet, with the seconds left until it prints itself`() {
        takePhoto("photo-1")

        assertEquals(preview("photo-1", secondsUntilPrint = 15), state)
    }

    private fun preview(photo: String, secondsUntilPrint: Int, canRetake: Boolean = true) =
        BoothState.Preview(photo, "sheet[$photo]", secondsUntilPrint, canRetake)

    @Test
    fun `the preview counts down and prints the sheet by itself after 15 seconds`() {
        takePhoto("photo-1")

        repeat(14) { clock.advance() }
        assertEquals(preview("photo-1", secondsUntilPrint = 1), state)
        assertEquals(emptyList<String>(), journal)

        clock.advance()
        assertEquals(BoothState.Printing, state)
        assertEquals(listOf("saved photo-1 + sheet[photo-1]", "printed sheet[photo-1]"), journal)
    }

    @Test
    fun `the printer gets the configured number of copies`() {
        booth = newBooth(copiesPerSession = 2)
        takePhoto("photo-1")

        booth.print()

        assertEquals(listOf("saved photo-1 + sheet[photo-1]", "printed sheet[photo-1] x2"), journal)
    }

    @Test
    fun `retaking goes back to the countdown and can only be used once per session`() {
        takePhoto("photo-1")
        clock.advance()

        booth.retake()
        assertEquals(BoothState.Countdown(7), state)

        repeat(7) { clock.advance() }
        camera.deliver("photo-2")
        assertEquals(preview("photo-2", secondsUntilPrint = 15, canRetake = false), state)

        booth.retake()
        assertEquals(preview("photo-2", secondsUntilPrint = 15, canRetake = false), state)
        repeat(15) { clock.advance() }
        assertEquals(listOf("saved photo-2 + sheet[photo-2]", "printed sheet[photo-2]"), journal)
    }

    @Test
    fun `the next guest gets their own retake`() {
        takePhoto("photo-1")
        booth.retake()
        repeat(7) { clock.advance() }
        camera.deliver("photo-2")
        booth.print()
        clock.advance() // pickup message
        assertEquals(BoothState.Home, state)

        takePhoto("photo-3")

        assertEquals(preview("photo-3", secondsUntilPrint = 15, canRetake = true), state)
    }

    @Test
    fun `printing saves the sheet with its original first, then prints it and goes back Home`() {
        takePhoto("photo-1")

        booth.print()

        assertEquals(BoothState.Printing, state)
        assertEquals(
            listOf("saved photo-1 + sheet[photo-1]", "printed sheet[photo-1]"),
            journal,
        )
        clock.advance()
        assertEquals(BoothState.Home, state)
    }

    @Test
    fun `if the camera fails while taking the photo the guest sees a friendly error and can try again`() {
        countDown()

        camera.fail()

        assertEquals(BoothState.Error(ErrorReason.Camera), state)
        booth.dismissError()
        assertEquals(BoothState.Home, state)
    }

    @Test
    fun `if the camera preview fails on Home the guest sees the friendly camera error`() {
        booth.cameraFailed()

        assertEquals(BoothState.Error(ErrorReason.Camera), state)
    }

    @Test
    fun `if the camera fails during the countdown the session stops at the friendly error`() {
        booth.startSession()
        clock.advance()

        booth.cameraFailed()
        repeat(2) { clock.advance() }

        assertEquals(BoothState.Error(ErrorReason.Camera), state)
    }

    @Test
    fun `if printing fails the sheet is still saved, the guest is told the operator will hand it over, and the booth goes back Home`() {
        printer.failing = true
        takePhoto("photo-1")

        booth.print()

        assertEquals(BoothState.Error(ErrorReason.Print), state)
        assertEquals(listOf("saved photo-1 + sheet[photo-1]"), journal)
        clock.advance()
        assertEquals(BoothState.Home, state)
    }

    @Test
    fun `if the printer never answers the booth gives up, tells the guest the operator will hand it over, and goes back Home`() {
        printer.hangs = true
        takePhoto("photo-1")

        booth.print()
        assertEquals(BoothState.Printing, state)

        clock.advance() // the print timeout runs out
        assertEquals(BoothState.Error(ErrorReason.Print), state)
        clock.advance()
        assertEquals(BoothState.Home, state)
    }
}
