package com.example.mvvm2.model.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.mvvm2.model.entity.Obra

@Dao
interface ObraDao {

    @Insert
    suspend fun incluir(item: Obra)

    @Query("SELECT * FROM obra")
    suspend fun obterTodas(): List<Obra>

    @Delete
    suspend fun remover(item: Obra)

    @Update
    suspend fun editar(item: Obra)
}