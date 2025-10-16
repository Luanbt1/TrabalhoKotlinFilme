package com.example.mvvm2.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cineasta")
data class Cineasta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val anosDeExperiencia: Int,
    val nacionalidade: String = "",
    val avaliacao: Float = 0f      // 0..5
)