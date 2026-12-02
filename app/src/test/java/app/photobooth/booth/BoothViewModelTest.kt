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
        booth = BoothViewModel(
            camera = camera,
            composer = FakeComposer(),
            storage = FakeStorage(journal),
            printer = printer,
            clock = clock,
        )
    }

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

    private fun takePhoto(photo: String) {
        booth.startSession()
        repeat(7) { clock.advance() }
        camera.deliver(photo)
    }

    @Test
    fun `the photo taken is shown composed into a sheet`() {
        takePhoto("photo-1")

        assertEquals(BoothState.Preview("photo-1", "sheet[photo-1]"), state)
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
        booth.startSession()
        repeat(7) { clock.advance() }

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
}
