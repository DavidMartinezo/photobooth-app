package app.photobooth.storage

/** Keeps every sheet and its original photo. Implemented by [PhotoRepository] with MediaStore. */
fun interface PhotoStorage<OriginalPhoto, Sheet> {
    /** Throws if the files could not be written. */
    suspend fun save(original: OriginalPhoto, sheet: Sheet)
}
