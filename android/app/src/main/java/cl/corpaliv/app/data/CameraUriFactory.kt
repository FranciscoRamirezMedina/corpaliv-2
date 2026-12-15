package cl.corpaliv.app.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

object CameraUriFactory {

    fun crearUri(context: Context): Uri {
        val carpetaFotos = File(context.filesDir, "perfil")

        if (!carpetaFotos.exists() && !carpetaFotos.mkdirs()) {
            throw IOException("No se pudo crear la carpeta para la foto")
        }

        val archivoFoto = File.createTempFile(
            "perfil_",
            ".jpg",
            carpetaFotos
        )

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            archivoFoto
        )
    }
}