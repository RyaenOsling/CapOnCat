package com.example.englishapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.ViewOutlineProvider
import android.widget.ImageView
import java.io.File
import java.io.FileOutputStream

// Работа с аватаркой: показать и сохранить
object Avatar {

    // Показать аватарку в круглом ImageView (если фото нет, отображается дефолтный кот-маскот)
    fun show(imageView: ImageView, path: String) {
        imageView.outlineProvider = ViewOutlineProvider.BACKGROUND
        imageView.clipToOutline = true
        if (path.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_cat_avatar)
            return
        }
        val bitmap = BitmapFactory.decodeFile(path)
        if (bitmap == null) {
            imageView.setImageResource(R.drawable.ic_cat_avatar)
        } else {
            imageView.setImageBitmap(bitmap)
        }
    }

    // Вырезать квадрат, уменьшить до 256x256 и сохранить в filesDir.
    // Возвращает путь к файлу или null, если не получилось
    fun save(context: Context, uri: Uri, login: String): String? {
        try {
            // Сначала узнаём размер картинки, чтобы не загружать огромное фото целиком
            val bounds = BitmapFactory.Options()
            bounds.inJustDecodeBounds = true
            val stream1 = context.contentResolver.openInputStream(uri) ?: return null
            BitmapFactory.decodeStream(stream1, null, bounds)
            stream1.close()

            var sample = 1
            while (bounds.outWidth / sample > 1024 || bounds.outHeight / sample > 1024) {
                sample *= 2
            }

            val options = BitmapFactory.Options()
            options.inSampleSize = sample
            val stream2 = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(stream2, null, options)
            stream2.close()
            if (original == null) return null

            // Вырезаем квадрат по центру
            val size = minOf(original.width, original.height)
            val x = (original.width - size) / 2
            val y = (original.height - size) / 2
            val square = Bitmap.createBitmap(original, x, y, size, size)

            // Уменьшаем до 256x256
            val small = Bitmap.createScaledBitmap(square, 256, 256, true)

            val file = File(context.filesDir, "avatar_" + login.hashCode() + ".png")
            val out = FileOutputStream(file)
            small.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.close()
            return file.absolutePath
        } catch (e: Exception) {
            return null
        }
    }
}
