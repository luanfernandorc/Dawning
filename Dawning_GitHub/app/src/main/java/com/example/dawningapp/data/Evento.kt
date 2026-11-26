package com.example.dawningapp.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "eventos",
    indices = [Index(value = ["data"])]
)
data class Evento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val titulo: String,

    val descricao: String = "",

    // Data no formato AAAA-MM-DD
    val data: String,

    val horario: String,

    val tipo: String = "Evento",

    // Minutos de antecedência para o lembrete.
    // null significa que não há lembrete.
    val lembreteMinutosAntes: Int? = null
)