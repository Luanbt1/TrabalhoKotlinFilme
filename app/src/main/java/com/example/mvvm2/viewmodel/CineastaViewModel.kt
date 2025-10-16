package com.example.mvvm2.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mvvm2.model.dao.CineastaDao
import com.example.mvvm2.model.entity.Cineasta
import kotlinx.coroutines.launch

class CineastaViewModel(private val dao: CineastaDao) : ViewModel() {
    var listaCineastas = mutableStateOf(listOf<Cineasta>()); private set

    init { carregarTodos() }

    fun registrarCineasta(
        nome: String,
        anos: Int,
        nacionalidade: String,
        avaliacao: Float
    ) = viewModelScope.launch {
        dao.incluir(Cineasta(nome = nome, anosDeExperiencia = anos,
            nacionalidade = nacionalidade, avaliacao = avaliacao))
        carregarTodos()
    }

    fun carregarTodos() = viewModelScope.launch {
        listaCineastas.value = dao.obterTodos()
    }

    fun atualizarCineasta(
        id: Int,
        nome: String,
        anos: Int,
        nacionalidade: String,
        avaliacao: Float
    ) = viewModelScope.launch {
        val atual = listaCineastas.value.find { it.id == id } ?: return@launch
        dao.atualizar(atual.copy(
            nome = nome,
            anosDeExperiencia = anos,
            nacionalidade = nacionalidade,
            avaliacao = avaliacao
        ))
        carregarTodos()
    }

    fun removerCineasta(cineasta: Cineasta) = viewModelScope.launch {
        dao.remover(cineasta)
        carregarTodos()
    }
}