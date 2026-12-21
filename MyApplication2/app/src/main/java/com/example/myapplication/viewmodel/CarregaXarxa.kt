package com.example.myapplication.viewmodel // Agrupa aquesta ajuda amb els altres components que gestionen estat de presentació.

import androidx.lifecycle.MutableLiveData // Permite modificar datos y notificar a sus observadores.
import androidx.lifecycle.ViewModel // Proporciona el receptor sobre el que s'enganxen aquestes funcions.
import androidx.lifecycle.viewModelScope // Ofrece coroutines que se cancelan al destruirse el ViewModel.
import com.example.myapplication.model.EstatCarrega
import com.google.gson.JsonParseException // Representa errores al convertir una respuesta JSON.
import kotlinx.coroutines.CancellationException // Permite propagar la cancelación normal de la coroutine.
import kotlinx.coroutines.Dispatchers // Proporciona dispatchers para elegir el contexto de ejecución.
import kotlinx.coroutines.launch // Inicia una coroutine ligada al ciclo de vida del ViewModel.
import kotlinx.coroutines.withContext // Ejecuta una operación dentro de un dispatcher concreto.
import retrofit2.HttpException // Representa respuestas HTTP fallidas lanzadas por Retrofit.
import retrofit2.Response // Representa la respuesta HTTP devuelta por Retrofit.
import java.io.IOException // Representa errores de red o lectura de la respuesta.

/**
 * Lógica de red compartida entre ViewModels (UsuarisViewModel, QuestionarisViewModel).
 * No es una clase base: son funciones sueltas que cada ViewModel llama tal como llamaba
 * a su propio método privado antes de unificarlas.
 */

/** Descarga una lista y publica el resultado o el error correspondiente. */
fun <T> ViewModel.carregarLlista(
    error: MutableLiveData<String?>, // Recibe el LiveData que publicará un eventual error de descarga.
    estatCarrega: MutableLiveData<EstatCarrega>,
    peticio: suspend () -> Response<List<T>>, // Recibe la petición Retrofit suspendible que devuelve una lista.
    alRebre: (List<T>) -> Unit // Recibe la función que procesa la lista tras una respuesta correcta.
) {
    viewModelScope.launch { // Cancela la petición automáticamente cuando se destruye el ViewModel.
        try {
            val resposta = withContext(Dispatchers.IO) { peticio() } // Ejecuta la petición en el dispatcher de entrada/salida.
            if (resposta.isSuccessful) {
                alRebre(resposta.body().orEmpty()) // Entrega la lista al ViewModel para actualizar su estado.
                error.value = null // Limpia el error anterior tras una carga correcta.
                estatCarrega.value = EstatCarrega.CARREGAT
            } else {
                error.value = "Error del servidor: ${resposta.code()}" // Publica el código HTTP recibido.
                estatCarrega.value = EstatCarrega.ERROR
            }
        } catch (exception: CancellationException) { // Detecta la cancelación normal de la coroutine.
            throw exception // Propaga la cancelación en lugar de tratarla como un error.
        } catch (exception: HttpException) {
            error.value = "Error del servidor: ${exception.code()}" // Publica el código HTTP de la excepción.
            estatCarrega.value = EstatCarrega.ERROR
        } catch (exception: IOException) {
            error.value = "No s'ha pogut connectar: ${exception.message}" // Publica el detalle disponible del error de red.
            estatCarrega.value = EstatCarrega.ERROR
        } catch (exception: JsonParseException) {
            error.value = "No s'ha pogut interpretar la resposta: ${exception.message}" // Informa del error de formato de respuesta.
            estatCarrega.value = EstatCarrega.ERROR
        }
    }
}

/** Ejecuta una alta, modificación o eliminación remota y publica el resultado o el error correspondiente. */
fun ViewModel.executarCanvi(
    error: MutableLiveData<String?>, // Recibe el LiveData que publicará un eventual error de la operación.
    peticio: suspend () -> Response<*>, // Recibe la llamada Retrofit para la operación solicitada.
    alExit: (Response<*>) -> Unit, // Recibe la acción para actualizar el estado tras una respuesta correcta.
    alAcabar: (Boolean) -> Unit = {} // Notifica opcionalmente a la interfaz si la operación terminó correctamente.
) {
    viewModelScope.launch { // Cancela la petición si se destruye el ViewModel.
        try {
            val resposta = withContext(Dispatchers.IO) { peticio() } // Ejecuta la petición en el dispatcher de entrada/salida.
            if (resposta.isSuccessful) {
                alExit(resposta) // Actualiza el estado local con el resultado confirmado.
                error.value = null // Limpia cualquier error anterior.
                alAcabar(true) // Informa a la interfaz de que el cambio se guardó.
            } else {
                error.value = "Error del servidor: ${resposta.code()}" // Publica el código HTTP del error.
                alAcabar(false) // Informa a la interfaz de que la operación no se completó.
            }
        } catch (exception: CancellationException) { // Detecta la cancelación normal de la coroutine.
            throw exception // Propaga la cancelación para no mostrarla como error.
        } catch (exception: HttpException) {
            error.value = "Error del servidor: ${exception.code()}" // Publica el código HTTP de la excepción.
            alAcabar(false) // Notifica el fallo a la interfaz.
        } catch (exception: IOException) {
            error.value = "No s'ha pogut connectar: ${exception.message}" // Publica el detalle disponible del error de conexión.
            alAcabar(false) // Notifica el fallo a la interfaz.
        } catch (exception: JsonParseException) {
            error.value = "No s'ha pogut interpretar la resposta: ${exception.message}" // Informa del error de formato recibido.
            alAcabar(false) // Notifica el fallo a la interfaz.
        }
    }
}
