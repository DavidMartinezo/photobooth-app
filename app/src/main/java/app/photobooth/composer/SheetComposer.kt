package app.photobooth.composer

/** Turns an original photo into the sheet that gets printed. Implemented by [PhotoComposer]. */
fun interface SheetComposer<OriginalPhoto, Sheet> {
    suspend fun compose(photo: OriginalPhoto): Sheet
}
