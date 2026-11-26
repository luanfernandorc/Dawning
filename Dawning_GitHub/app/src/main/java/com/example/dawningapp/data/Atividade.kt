package com.example.dawningapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "atividades")
data class Atividade(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nome: String,

    val horario: String,

    val categoria: String,

    // Dias da semana: 1 = segunda e 7 = domingo.
    // Exemplo: "1,2,3,4,5"
    val diasSemana: String = "1,2,3,4,5,6,7",

    val ativa: Boolean = true
)