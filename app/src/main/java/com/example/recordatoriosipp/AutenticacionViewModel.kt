
package com.example.recordatoriosipp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class AutenticacionViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    var usuario by mutableStateOf<FirebaseUser?>(auth.currentUser)
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    private val listener = FirebaseAuth.AuthStateListener {
        usuario = it.currentUser
    }

    init {
        auth.addAuthStateListener(listener)
    }

    fun registrar(correo: String, contrasena: String) {
        autenticar(correo, contrasena, true)
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        autenticar(correo, contrasena, false)
    }

    private fun autenticar(
        correo: String,
        contrasena: String,
        registro: Boolean
    ) {
        if (cargando) return

        error = null

        if (correo.isBlank() || contrasena.isBlank()) {
            error = "Completa todos los campos."
            return
        }

        if (contrasena.length < 6) {
            error = "La contraseña debe tener al menos 6 caracteres."
            return
        }

        cargando = true

        val tarea = if (registro) {
            auth.createUserWithEmailAndPassword(
                correo.trim(), contrasena
            )
        } else {
            auth.signInWithEmailAndPassword(
                correo.trim(), contrasena
            )
        }

        tarea.addOnCompleteListener { resultado ->
            cargando = false

            if (resultado.isSuccessful) {
                usuario = auth.currentUser
                error = null
            } else {
                error = if (registro) {
                    "No se pudo registrar el usuario."
                } else {
                    "No se pudo iniciar sesión. Verifica tus datos."
                }
            }
        }
    }

    fun cerrarSesion() {
        auth.signOut()
        usuario = null
        error = null
    }

    fun limpiarError() {
        error = null
    }

    override fun onCleared() {
        auth.removeAuthStateListener(listener)
        super.onCleared()
    }
}
