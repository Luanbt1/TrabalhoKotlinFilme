package com.example.mvvm2.model.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "obra",
    foreignKeys = [ForeignKey(
        entity = Cineasta::class,
        parentColumns = ["id"],
        childColumns = ["cineastaId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("cineastaId")]
)
data class Obra(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val cineastaId: Int,
    val genero: String,
    val classificacao: Int,
    val anoLancamento: Int
)