package app.photobooth.booth

/**
 * Where the booth is in a guest's session. [OriginalPhoto] and [Sheet] are the image types
 * (Bitmap in the app, plain values in tests).
 */
sealed interface BoothState<out OriginalPhoto, out Sheet> {

    /** Home: camera preview and the "Take your photo" button. */
    data object Home : BoothState<Nothing, Nothing>

    /** Big number over the camera preview; [secondsLeft] counts down to 1. */
    data class Countdown(val secondsLeft: Int) : BoothState<Nothing, Nothing>

    /** The photo is being taken (white flash) and the sheet composed. */
    data object Capturing : BoothState<Nothing, Nothing>

    /**
     * The composed [sheet]; saved with its [original] when it prints. It prints itself when
     * [secondsUntilPrint] runs out. [canRetake] until the guest used their one retake.
     */
    data class Preview<OriginalPhoto, Sheet>(
        val original: OriginalPhoto,
        val sheet: Sheet,
        val secondsUntilPrint: Int,
        val canRetake: Boolean,
    ) : BoothState<OriginalPhoto, Sheet>

    /** The sheet went to the printer: "Pick up your photo". */
    data object Printing : BoothState<Nothing, Nothing>

    /** Something failed; the guest sees a friendly message instead of a crash. */
    data class Error(val reason: ErrorReason) : BoothState<Nothing, Nothing>

    /** Whether the live camera preview is on screen (and may report camera errors). */
    val showsCamera: Boolean
        get() = this == Home || this is Countdown || this == Capturing
}

enum class ErrorReason {
    /** The camera could not be turned on or could not take the photo. */
    Camera,

    /** The sheet could not be composed or saved. */
    Sheet,

    /** The sheet is saved but could not be printed; the operator hands it over. */
    Print,
}
