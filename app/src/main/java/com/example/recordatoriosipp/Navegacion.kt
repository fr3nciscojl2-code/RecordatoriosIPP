package com.example.recordatoriosipp

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun Navegacion(
    preferenciasViewModel: PreferenciasViewModel
) {
    val autenticacionViewModel: AutenticacionViewModel =
        viewModel()

    val usuario = autenticacionViewModel.usuario

    if (usuario == null) {
        PantallaAutenticacion(
            viewModel = autenticacionViewModel
        )
    } else {
        key(usuario.uid) {
            NavegacionPrincipal(
                preferenciasViewModel = preferenciasViewModel,
                usuarioId = usuario.uid,
                correoUsuario = usuario.email.orEmpty(),
                onCerrarSesion = {
                    autenticacionViewModel.cerrarSesion()
                }
            )
        }
    }
}

@Composable
private fun NavegacionPrincipal(
    preferenciasViewModel: PreferenciasViewModel,
    usuarioId: String,
    correoUsuario: String,
    onCerrarSesion: () -> Unit
) {
    val navController = rememberNavController()

    val application =
        LocalContext.current.applicationContext as Application

    val propietario = remember(usuarioId) {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }

    DisposableEffect(propietario) {
        onDispose {
            propietario.viewModelStore.clear()
        }
    }

    val factory = remember(application, usuarioId) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                if (modelClass.isAssignableFrom(
                        RecordatoriosViewModel::class.java
                    )
                ) {
                    return RecordatoriosViewModel(
                        application,
                        usuarioId
                    ) as T
                }

                throw IllegalArgumentException(
                    "ViewModel desconocido"
                )
            }
        }
    }

    val recordatoriosViewModel: RecordatoriosViewModel =
        viewModel(
            viewModelStoreOwner = propietario,
            key = "recordatorios_$usuarioId",
            factory = factory
        )

    val preferencias by preferenciasViewModel
        .preferencias.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "inicio"
    ) {
        composable("inicio") {
            PantallaRecordatorios(
                onCrearClick = {
                    navController.navigate("crear")
                },
                onRecordatorioClick = { id ->
                    navController.navigate("detalle/$id")
                },
                viewModel = recordatoriosViewModel,
                preferencias = preferencias,
                onConfiguracionClick = {
                    navController.navigate("configuracion")
                }
            )
        }

        composable("configuracion") {
            PantallaConfiguracion(
                viewModel = preferenciasViewModel,
                onVolver = {
                    navController.popBackStack()
                },
                correoUsuario = correoUsuario,
                onCerrarSesion = onCerrarSesion
            )
        }

        composable("crear") {
            PantallaCrearRecordatorio(
                onGuardar = {
                        titulo, descripcion, categoria, prioridad ->

                    recordatoriosViewModel.agregarRecordatorio(
                        titulo,
                        descripcion,
                        categoria,
                        prioridad
                    )

                    navController.popBackStack()
                },
                onCancelar = {
                    navController.popBackStack()
                }
            )
        }

        composable("detalle/{id}") { backStackEntry ->

            val id = backStackEntry.arguments
                ?.getString("id")
                .orEmpty()

            val estado by recordatoriosViewModel
                .estado.collectAsStateWithLifecycle()

            val recordatorio = (estado as? EstadoApp.Exito)
                ?.recordatorios
                ?.find { it.id == id }

            if (recordatorio != null) {
                PantallaDetalleRecordatorio(
                    recordatorio = recordatorio,
                    onVolver = {
                        navController.popBackStack()
                    },
                    onActualizar = { actualizado ->
                        recordatoriosViewModel
                            .actualizarRecordatorio(actualizado)
                    },
                    onEliminar = { recordatorioId ->
                        recordatoriosViewModel
                            .eliminarRecordatorio(recordatorioId)
                    }
                )
            }
        }
    }
}