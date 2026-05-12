package com.example.blur_o_matic.worker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.util.Log
import androidx.core.content.res.ResourcesCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.blur_o_matic.DELAY_TIME_MILLIS
import com.example.blur_o_matic.KEY_IMAGE_URI
import kotlinx.coroutines.delay

private const val TAG = "BlurWorker"

class BlurWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val resourceUri = inputData.getString(KEY_IMAGE_URI)

        makeStatusNotification("Blurring image", applicationContext)
        delay(DELAY_TIME_MILLIS)

        return try {
            if (resourceUri.isNullOrEmpty()) {
                Log.e(TAG, "Invalid input uri")
                throw IllegalArgumentException("Invalid input uri")
            }

            // Nạp Bitmap từ URI (hỗ trợ cả android.resource)
            val bitmap = getBitmapFromUri(applicationContext, resourceUri)
                ?: throw RuntimeException("Failed to decode bitmap")

            val output = blurBitmap(bitmap, applicationContext)

            // Lưu vào file tạm
            val outputUri = writeBitmapToFile(applicationContext, output)

            val outputData = workDataOf(KEY_IMAGE_URI to outputUri.toString())

            Result.success(outputData)
        } catch (throwable: Throwable) {
            Log.e(TAG, "Error applying blur", throwable)
            Result.failure()
        }
    }

    private fun getBitmapFromUri(context: Context, uriString: String): Bitmap? {
        val uri = Uri.parse(uriString)
        if (uri.scheme == "android.resource") {
            // Xử lý nạp từ resource (bao gồm cả VectorDrawable)
            val resourceId = uri.lastPathSegment?.toIntOrNull() ?: return null
            val drawable = ResourcesCompat.getDrawable(context.resources, resourceId, context.theme) ?: return null
            
            if (drawable is BitmapDrawable) return drawable.bitmap
            
            val bitmap = Bitmap.createBitmap(
                drawable.intrinsicWidth.coerceAtLeast(1),
                drawable.intrinsicHeight.coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            return bitmap
        } else {
            // Nạp từ File hoặc ContentResolver
            return context.contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it)
            }
        }
    }
}
