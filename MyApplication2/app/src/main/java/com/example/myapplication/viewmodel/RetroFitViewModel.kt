package com.example.myapplication.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.Usuari
import com.example.myapplication.jsonserverdb.Api
import kotlinx.coroutines.launch
import androidx.fragment.app.viewModels

class RetroFitViewModel : ViewModel() {

    private val _usuaris = MutableLiveData<List<Usuari>>()
    val usuaris: LiveData<List<Usuari>> = _usuaris

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        carregarUsuaris()
    }

    fun carregarUsuaris() {
        viewModelScope.launch {
            try {
                val resposta = Api.API().llistaUsuaris()
                if (resposta.isSuccessful) {
                    _usuaris.value = resposta.body().orEmpty()
                    _error.value = null
                } else {
                    _error.value = "Error del servidor: ${resposta.code()}"
                }
            } catch (exception: Exception) {
                _error.value = "No s'ha pogut connectar: ${exception.message}"
            }
        }
    }
}