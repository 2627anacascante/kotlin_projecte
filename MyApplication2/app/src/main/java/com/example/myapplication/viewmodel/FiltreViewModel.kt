package com.example.myapplication.viewmodel // Agrupa este ViewModel con los demás componentes que gestionan estado de presentación.

import androidx.lifecycle.LiveData // Expone datos observables de solo lectura a las vistas.
import androidx.lifecycle.MutableLiveData // Permite al ViewModel modificar datos y notificar a sus observadores.
import androidx.lifecycle.ViewModel // Proporciona un estado que sobrevive a cambios de configuración de la pantalla.
import com.example.myapplication.FiltreUsuaris // Importa el modelo que contiene los criterios de filtrado de usuarios.

class FiltreViewModel : ViewModel() { // Declara el componente que conserva y actualiza el filtro de usuarios.

    private val _filtre = MutableLiveData(FiltreUsuaris()) // Inicializa el filtro con sus valores predeterminados y permite cambiarlo internamente.
    val filtre: LiveData<FiltreUsuaris> = _filtre // Publica el filtro como solo lectura para que las vistas puedan observarlo.

    fun aplicarFiltre(nouFiltre: FiltreUsuaris) { // Recibe y establece un conjunto completo de nuevos criterios.
        _filtre.value = nouFiltre // Actualiza el dato observable y notifica a los componentes suscritos.
    } // Finaliza la aplicación del filtro.

    /** Actualiza únicamente el texto de búsqueda, normalmente cada vez que cambia el contenido del SearchView. */
    fun canviaText(text: String) { // Recibe el nuevo texto que se usará para buscar usuarios.
        val actual = _filtre.value ?: FiltreUsuaris() // Lee el filtro actual o crea uno predeterminado si aún no hay valor.
        if (actual.text != text) aplicarFiltre(actual.copy(text = text)) // Si el texto cambió, conserva los demás criterios y publica una copia actualizada.
    } // Finaliza la actualización del criterio de texto.

    fun netejarFiltre() { // Restablece todos los criterios del filtro a sus valores iniciales.
        aplicarFiltre(FiltreUsuaris()) // Crea un filtro predeterminado y lo publica para actualizar a sus observadores.
    } // Finaliza la limpieza del filtro.
} // Finaliza la declaración de FiltreViewModel.
