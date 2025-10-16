package com.example.mvvm2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mvvm2.model.dao.ObraDao

class ObraVMFactory(
    private val fonte: ObraDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ObraViewModel::class.java)) {
            return ObraViewModel(fonte) as T
        }
        throw IllegalArgumentException("ViewModel desconhecido")
    }
}