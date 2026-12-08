package com.example.recordatoriosipp

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

class RecordatorioFirestoreService(
    usuarioId: String
) {

    private val firestore = FirebaseFirestore.getInstance()

    private val coleccion = firestore
        .collection("usuarios")
        .document(usuarioId)
        .collection("recordatorios")

    suspend fun guardarRecordatorio(
        recordatorio: RecordatorioDto
    ) {
        coleccion
            .document(recordatorio.id)
            .set(recordatorio)
            .await()
    }

    suspend fun obtenerRecordatorios(): List<RecordatorioDto> {

        val resultado = coleccion
            .get(Source.SERVER)
            .await()

        return resultado.documents.map { documento ->

            RecordatorioDto(
                id = documento.id,
                titulo = requireNotNull(
                    documento.getString("titulo")
                ),
                descripcion = requireNotNull(
                    documento.getString("descripcion")
                ),
                categoria = requireNotNull(
                    documento.getString("categoria")
                ),
                prioridad = requireNotNull(
                    documento.getString("prioridad")
                ),
                completado = requireNotNull(
                    documento.getBoolean("completado")
                ),
                fechaLimite = documento.getString("fechaLimite"),
                actualizadoEn = requireNotNull(
                    documento.getLong("actualizadoEn")
                ),
                eliminado = requireNotNull(
                    documento.getBoolean("eliminado")
                )
            )
        }
    }
}