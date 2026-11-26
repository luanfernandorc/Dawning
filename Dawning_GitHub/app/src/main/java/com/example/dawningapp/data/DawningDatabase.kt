package com.example.dawningapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Atividade::class,
        ConclusaoAtividade::class,
        Evento::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DawningDatabase : RoomDatabase() {

    abstract fun atividadeDao(): AtividadeDao

    abstract fun conclusaoAtividadeDao(): ConclusaoAtividadeDao

    abstract fun eventoDao(): EventoDao

    companion object {

        @Volatile
        private var INSTANCE: DawningDatabase? = null

        fun getDatabase(context: Context): DawningDatabase {

            return INSTANCE ?: synchronized(this) {

                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    DawningDatabase::class.java,
                    "dawning_database"
                ).build()

                INSTANCE = instancia

                instancia
            }
        }
    }
}