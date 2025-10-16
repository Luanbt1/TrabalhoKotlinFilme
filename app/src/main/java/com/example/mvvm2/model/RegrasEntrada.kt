package com.example.mvvm2.model

import java.util.concurrent.atomic.AtomicInteger

object RegrasEntrada {

    private val sequencia = AtomicInteger(0)

    fun proximoId(): Int = sequencia.getAndIncrement()

    fun camposInvalidos(titulo: String, idCineasta: Int): Boolean {
        return titulo.isBlank() || idCineasta <= 0
    }
}