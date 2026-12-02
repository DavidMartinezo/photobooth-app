package app.photobooth.booth

import kotlinx.coroutines.delay
import kotlin.time.Duration

/** The passing of time during a session (countdown, "pick up your photo" message). */
fun interface BoothClock {
    suspend fun wait(duration: Duration)
}

/** The real clock. */
object SystemBoothClock : BoothClock {
    override suspend fun wait(duration: Duration) = delay(duration)
}
