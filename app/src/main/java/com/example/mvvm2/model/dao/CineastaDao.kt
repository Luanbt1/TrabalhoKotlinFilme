package com.example.mvvm2.model.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mvvm2.model.entity.Cineasta
@Dao
interface CineastaDao {
    @Insert suspend fun incluir(cineasta: Cineasta)
    @Query("SELECT * FROM cineasta") suspend fun obterTodos(): List<Cineasta>

    @Update
    suspend fun atualizar(cineasta: Cineasta)
    @Delete
    suspend fun remover(cineasta: Cineasta)
}