package cl.corpaliv.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.perfilDataStore by preferencesDataStore(name = "perfil")

class PerfilFotoViewModel(application: Application) : AndroidViewModel(application) {

    private val almacenamiento = application.perfilDataStore

    fun observarFoto(nombreUsuario: String): Flow<String?> {
        val clave = stringPreferencesKey("foto_perfil_$nombreUsuario")
        return almacenamiento.data.map { preferencias -> preferencias[clave] }
    }

    fun guardarFoto(nombreUsuario: String, uri: String) {
        viewModelScope.launch {
            val clave = stringPreferencesKey("foto_perfil_$nombreUsuario")
            almacenamiento.edit { preferencias ->
                preferencias[clave] = uri
            }
        }
    }

    fun eliminarFoto(nombreUsuario: String) {
        viewModelScope.launch {
            val clave = stringPreferencesKey("foto_perfil_$nombreUsuario")
            almacenamiento.edit { preferencias ->
                preferencias.remove(clave)
            }
        }
    }
}