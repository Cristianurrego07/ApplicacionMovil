package com.example.app.data

import android.content.Context
import androidx.core.content.edit

class SesionPreferencias(context: Context) {

    private val prefs = context.getSharedPreferences(
        "sesion",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val CLAVE_ID_USUARIO = "id_usuario"
        private const val SIN_SESION = -1L
    }

    fun guardar(idUsuario: Long, token: String?) {
        prefs.edit {
            putLong(CLAVE_ID_USUARIO, idUsuario)
            putString("token", token)
        }
    }

    fun leer(): Long {
        return prefs.getLong(CLAVE_ID_USUARIO, SIN_SESION)
    }

    fun leerToken(): String? = prefs.getString("token", null)

    fun borrar() {
        prefs.edit {
            remove(CLAVE_ID_USUARIO)
            remove("token")
        }
    }
}