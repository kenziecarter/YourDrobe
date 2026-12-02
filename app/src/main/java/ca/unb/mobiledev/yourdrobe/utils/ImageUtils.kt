package ca.unb.mobiledev.yourdrobe.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.io.File

object ImageUtils {

    fun decodeClothingImage(
        file: File,
        requiredWidth: Int,
        requiredHeight: Int
    ): Bitmap? {

        if (!file.exists()) return null

        // Read the image dimensions without loading the full image.
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeFile(file.absolutePath, bounds)

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null
        }

        // Reduce the image resolution to suit the screen.
        var sampleSize = 1

        while (
            bounds.outWidth / sampleSize > requiredWidth * 2 ||
            bounds.outHeight / sampleSize > requiredHeight * 2
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }

        val bitmap = BitmapFactory.decodeFile(
            file.absolutePath,
            options
        ) ?: return null

        // Read the orientation saved by the camera.
        val orientation = try {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        // Apply the required rotation or flip.
        val matrix = Matrix()

        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL ->
                matrix.postScale(-1f, 1f)

            ExifInterface.ORIENTATION_ROTATE_180 ->
                matrix.postRotate(180f)

            ExifInterface.ORIENTATION_FLIP_VERTICAL ->
                matrix.postScale(1f, -1f)

            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_90 ->
                matrix.postRotate(90f)

            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(-90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_270 ->
                matrix.postRotate(-90f)
        }

        // Return the original bitmap if no transformation is needed.
        if (matrix.isIdentity) {
            return bitmap
        }

        return try {
            Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                matrix,
                true
            ).also {
                if (it !== bitmap) {
                    bitmap.recycle()
                }
            }
        } catch (e: Exception) {
            bitmap
        }
    }
}
