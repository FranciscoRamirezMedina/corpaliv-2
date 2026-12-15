package cl.corpaliv.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.IOException

internal fun importarFotoGaleria(context: Context, origen: Uri): Uri {
    val resolver = context.contentResolver
    val limites = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }

    val entrada = resolver.openInputStream(origen)
        ?: throw IOException("No se pudo abrir la imagen")
    entrada.use {
        BitmapFactory.decodeStream(it, null, limites)
    }

    if (limites.outWidth <= 0 || limites.outHeight <= 0) {
        throw IOException("Imagen no compatible")
    }

    var muestra = 1
    while (maxOf(limites.outWidth, limites.outHeight) / muestra > 1600) {
        muestra *= 2
    }

    val opciones = BitmapFactory.Options().apply {
        inSampleSize = muestra
    }

    val bitmap = resolver.openInputStream(origen)?.use {
        BitmapFactory.decodeStream(it, null, opciones)
    } ?: throw IOException("No se pudo leer la imagen")

    val orientacion = runCatching {
        resolver.openInputStream(origen)?.use {
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

    val matriz = Matrix().apply {
        when (orientacion) {
            ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                setRotate(90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                setRotate(-90f)
                postScale(-1f, 1f)
            }
        }
    }

    val ajustada = if (matriz.isIdentity) bitmap else {
        Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true
        )
    }

    try {
        val destino = CameraUriFactory.crearUri(context)

        try {
            val salida = resolver.openOutputStream(destino)
                ?: throw IOException("No se pudo crear la foto")

            salida.use {
                if (!ajustada.compress(Bitmap.CompressFormat.JPEG, 85, it)) {
                    throw IOException("No se pudo guardar la foto")
                }
            }
            return destino
        } catch (e: Exception) {
            runCatching { resolver.delete(destino, null, null) }
            throw e
        }
    } finally {
        if (ajustada !== bitmap) ajustada.recycle()
        bitmap.recycle()
    }
}
