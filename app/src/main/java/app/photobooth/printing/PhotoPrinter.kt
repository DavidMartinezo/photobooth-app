package app.photobooth.printing

/**
 * Prints sheets. v1 falls back to [SystemPrintPrinter] (Android's print dialog);
 * direct IPP printing comes later.
 */
fun interface PhotoPrinter<Sheet> {
    /**
     * Prints [copies] copies of [sheet]. Returns once the printer (or the print dialog) is
     * done with them. Throws if it fails.
     */
    suspend fun print(sheet: Sheet, copies: Int)
}
