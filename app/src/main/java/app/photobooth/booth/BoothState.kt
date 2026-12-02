package app.photobooth.booth

/** Where the booth is in a guest's session. [Sheet] is the image type of a composed sheet. */
sealed interface BoothState<out Sheet> {

    /** Home: camera preview and the "Take your photo" button. */
    data object Home : BoothState<Nothing>

    /** Big number over the camera preview; [secondsLeft] counts down to 1. */
    data class Countdown(val secondsLeft: Int) : BoothState<Nothing>

    /** The photo is being taken (white flash) and the sheet composed. */
    data object Capturing : BoothState<Nothing>

    /** The composed [sheet], waiting for the guest to print it. */
    data class Preview<Sheet>(val sheet: Sheet) : BoothState<Sheet>

    /** The sheet went to the printer: "Pick up your photo". */
    data object Printing : BoothState<Nothing>

    /** Something failed; the guest sees a friendly message and can go back to Home. */
    data class Error(val reason: ErrorReason) : BoothState<Nothing>
}

enum class ErrorReason {
    /** The camera could not be turned on or could not take the photo. */
    Camera,

    /** The sheet could not be composed or saved. */
    Sheet,

    /** The sheet is saved but could not be printed; the operator hands it over. */
    Print,
}
