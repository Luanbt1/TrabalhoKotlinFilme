package com.example.mvvm2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mvvm2.model.dao.CineastaDao
class CineastaVMFactory(
    private val fonte: CineastaDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CineastaViewModel::class.java)) {
            return CineastaViewModel(fonte) as T
        }
        throw IllegalArgumentException("ViewModel desconhecido")
    }
}