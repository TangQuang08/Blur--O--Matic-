package com.example.blur_o_matic.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import androidx.annotation.WorkerThread
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.blur_o_matic.BLUR_NOTIFICATION_CHANNEL_DESCRIPTION
import com.example.blur_o_matic.BLUR_NOTIFICATION_CHANNEL_NAME
import com.example.blur_o_matic.BLUR_NOTIFICATION_TITLE
import com.example.blur_o_matic.CHANNEL_ID
import com.example.blur_o_matic.NOTIFICATION_ID
import com.example.blur_o_matic.OUTPUT_PATH
import com.example.blur_o_matic.R
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

fun makeStatusNotification(message: String, context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = BLUR_NOTIFICATION_CHANNEL_NAME
        val description = BLUR_NOTIFICATION_CHANNEL_DESCRIPTION
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, name, importance)
        channel.description = description

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?
        notificationManager?.createNotificationChannel(channel)
    }

    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle(BLUR_NOTIFICATION_TITLE)
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setVibrate(LongArray(0))

    NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
}

@WorkerThread
fun blurBitmap(bitmap: Bitmap, context: Context): Bitmap {
    var rsContext: RenderScript? = null
    try {
        val output = Bitmap.createBitmap(
            bitmap.width, bitmap.height, bitmap.config ?: Bitmap.Config.ARGB_8888
        )
        rsContext = RenderScript.create(context, RenderScript.ContextType.NORMAL)
        val inAlloc = Allocation.createFromBitmap(rsContext, bitmap)
        val outAlloc = Allocation.createTyped(rsContext, inAlloc.type)
        val theIntrinsic = ScriptIntrinsicBlur.create(rsContext, Element.U8_4(rsContext))
        theIntrinsic.setRadius(10f)
        theIntrinsic.setInput(inAlloc)
        theIntrinsic.forEach(outAlloc)
        outAlloc.copyTo(output)

        return output
    } finally {
        rsContext?.finish()
    }
}

@Throws(IOException::class)
fun writeBitmapToFile(applicationContext: Context, bitmap: Bitmap): Uri {
    val name = String.format("blur-filter-output-%s.png", UUID.randomUUID().toString())
    val outputDir = File(applicationContext.filesDir, OUTPUT_PATH)
    if (!outputDir.exists()) {
        outputDir.mkdirs()
    }
    val outputFile = File(outputDir, name)
    var out: FileOutputStream? = null
    try {
        out = FileOutputStream(outputFile)
        bitmap.compress(Bitmap.CompressFormat.PNG, 0, out)
    } finally {
        out?.let {
            try {
                it.close()
            } catch (ignore: IOException) {
            }
        }
    }
    return Uri.fromFile(outputFile)
}
