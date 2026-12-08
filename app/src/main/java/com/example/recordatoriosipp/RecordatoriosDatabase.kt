package com.example.recordatoriosipp

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RecordatorioEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RecordatoriosDatabase : RoomDatabase() {

    abstract fun recordatorioDao(): RecordatorioDao

    companion object {

        private val instancias =
            mutableMapOf<String, RecordatoriosDatabase>()

        fun obtenerInstancia(
            context: Context,
            usuarioId: String
        ): RecordatoriosDatabase {
            return synchronized(this) {
                instancias.getOrPut(usuarioId) {
                    Room.databaseBuilder(
                        context.applicationContext,
                        RecordatoriosDatabase::class.java,
                        "recordatorios_db_$usuarioId"
                    ).build()
                }
            }
        }
    }
}