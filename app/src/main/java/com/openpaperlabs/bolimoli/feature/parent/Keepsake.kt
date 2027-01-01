package com.openpaperlabs.bolimoli.feature.parent

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.Log
import androidx.core.content.FileProvider
import com.openpaperlabs.bolimoli.R
import java.io.File
import java.io.IOException

private const val SIZE = 1080

/** A picture card that goes with a recording, and the two sent together to whoever the grown-up picks. */
object Keepsake {

    private fun card(context: Context, childName: String, date: String, out: File) {
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(255, 248, 225))
        val frame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 24f
            color = Color.rgb(91, 63, 214)
        }
        canvas.drawRoundRect(48f, 48f, SIZE - 48f, SIZE - 48f, 60f, 60f, frame)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = Color.rgb(46, 32, 84)
        }
        fun line(value: String, y: Float, size: Float) {
            text.textSize = size
            // A long name is made to fit inside the frame
            val width = text.measureText(value)
            if (width > SIZE - 200f) text.textSize = size * (SIZE - 200f) / width
            canvas.drawText(value, SIZE / 2f, y, text)
        }
        line(childName, 440f, 120f)
        line(context.getString(R.string.ui_keep_card), 580f, 64f)
        line(date, 700f, 48f)
        line(context.getString(R.string.app_name), 940f, 48f)
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    /** False when nothing on the phone can send it. Nothing leaves the phone unless an app is picked. */
    fun share(context: Context, recording: File, childName: String, date: String): Boolean = try {
        // Only this folder of the cache is open to other apps
        val folder = File(context.cacheDir, "printables").apply { mkdirs() }
        val sound = recording.copyTo(File(folder, "reading.m4a"), overwrite = true)
        val picture = File(folder, "reading.png").also { card(context, childName, date, it) }
        val uris = ArrayList(listOf(sound, picture).map {
            FileProvider.getUriForFile(context, "${context.packageName}.files", it)
        })
        val send = Intent(Intent.ACTION_SEND_MULTIPLE)
            .setType("*/*")
            .putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        // The chooser passes the permission on only for what is in the clip data
        send.clipData = ClipData.newRawUri("", uris[0]).apply { addItem(ClipData.Item(uris[1])) }
        context.startActivity(Intent.createChooser(send, null))
        true
    } catch (e: IOException) {
        Log.w("Keepsake", "Could not prepare the card", e)
        false
    } catch (e: ActivityNotFoundException) {
        Log.w("Keepsake", "Nothing can send it", e)
        false
    }
}
