package com.openpaperlabs.bolimoli.core.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.Log
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File
import kotlin.math.max

/** Reads the words in a picture on the phone itself. Nothing is sent anywhere. */
object TextRecognizer {
    private const val TAG = "TextRecognizer"

    /** Large enough for a page of a school book, small enough to be read in a few seconds. */
    private const val LONGEST_SIDE = 2000

    /** The text found, empty when there is none, or null when the picture or the model could not be read. Slow. */
    fun read(context: Context, picture: Uri, dataDir: File, model: String): String? = try {
        val bitmap = load(context, picture)
        val api = TessBaseAPI()
        try {
            if (!api.init(dataDir.path, model)) {
                null
            } else {
                api.setImage(bitmap)
                OcrText.tidy(api.utF8Text.orEmpty())
            }
        } finally {
            api.recycle()
            bitmap.recycle()
        }
    } catch (e: Exception) {
        Log.w(TAG, "Could not read the picture", e)
        null
    }

    private fun load(context: Context, picture: Uri): Bitmap =
        // ImageDecoder also turns the photo the way it was taken
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, picture)) { decoder, info, _ ->
            val longest = max(info.size.width, info.size.height)
            if (longest > LONGEST_SIDE) {
                decoder.setTargetSize(
                    info.size.width * LONGEST_SIDE / longest,
                    info.size.height * LONGEST_SIDE / longest
                )
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = true
        }.let { it.copy(Bitmap.Config.ARGB_8888, false).also { _ -> it.recycle() } }
}
