package com.example.mvvm2.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mvvm2.model.RegrasEntrada
import com.example.mvvm2.model.dao.ObraDao
import com.example.mvvm2.model.entity.Obra
import kotlinx.coroutines.launch

class ObraViewModel(private val dao: ObraDao) : ViewModel() {

    var listaObras = mutableStateOf(listOf<Obra>())
        private set

    init { carregarObras() }

    private fun carregarObras() = viewModelScope.launch {
        listaObras.value = dao.obterTodas()
    }

    fun incluirObra(titulo: String, cineastaId: Int, genero: String, classificacao: Int, anoLancamento: Int): String {
        if (titulo.isBlank()) return "Informe um título válido!"
        viewModelScope.launch {
            dao.incluir(Obra(0, titulo, cineastaId, genero, classificacao, anoLancamento))
            carregarObras()
        }
        return "Obra salva!"
    }

    fun atualizarObra(id: Int, titulo: String, cineastaId: Int, genero: String, classificacao: Int, anoLancamento: Int): String {
        if (titulo.isBlank()) return "Título não pode ficar em branco!"
        val atual = listaObras.value.find { it.id == id } ?: return "Registro não encontrado"
        val novo = atual.copy(titulo = titulo, cineastaId = cineastaId, genero = genero, classificacao = classificacao, anoLancamento = anoLancamento)
        viewModelScope.launch { dao.editar(novo); carregarObras() }
        return "Obra atualizada!"
    }

    fun removerObra(obra: Obra) = viewModelScope.launch { dao.remover(obra); carregarObras() }
}