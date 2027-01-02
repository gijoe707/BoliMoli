package com.openpaperlabs.bolimoli.core.ocr

import android.content.Context
import com.openpaperlabs.bolimoli.core.speech.PackDownloads
import java.io.File

/** The text recognition model of each script: a small on-demand pack, so only those who photograph pages fetch it. */
object OcrPacks {
    val downloads = PackDownloads("ocr_") { context, model -> dataDir(context, model) != null }

    /** The folder Tesseract is pointed at, which holds tessdata/, or null when [model] is not downloaded. */
    fun dataDir(context: Context, model: String): File? {
        val assets = downloads.assetsPath(context, model) ?: return null
        return File(assets).takeIf { File(it, "tessdata/$model.traineddata").isFile }
    }
}
