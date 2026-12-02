package app.photobooth.composer

/** Turns an original photo into the sheet that gets printed. Implemented by [PhotoComposer]. */
fun interface SheetComposer<Photo, Sheet> {
    suspend fun compose(photo: Photo): Sheet
}
