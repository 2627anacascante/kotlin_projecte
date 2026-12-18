package com.example.myapplication.viewmodel // Agrupa el ViewModel con los componentes que gestionan estado de presentación.

import androidx.lifecycle.LiveData // Permite exponer datos observables de solo lectura a las vistas.
import androidx.lifecycle.MutableLiveData // Permite modificar datos y notificar a sus observadores.
import androidx.lifecycle.ViewModel // Proporciona un estado que sobrevive a cambios de configuración.
import androidx.lifecycle.viewModelScope // Ofrece coroutines que se cancelan al destruirse el ViewModel.
import com.google.gson.JsonParseException // Representa errores al convertir una respuesta JSON.
import com.example.myapplication.Ambit // Importa el tipo que representa el ámbito de un cuestionario.
import com.example.myapplication.Questionari // Importa el modelo de datos de cada cuestionario.
import com.example.myapplication.RepositoriQuestionaris // Importa el repositorio que conserva los cuestionarios.
import com.example.myapplication.jsonserverdb.Api // Proporciona el servicio Retrofit de la API.
import kotlinx.coroutines.CancellationException // Permite propagar la cancelación normal de la coroutine.
import kotlinx.coroutines.Dispatchers // Proporciona dispatchers para elegir el contexto de ejecución.
import kotlinx.coroutines.launch // Inicia una coroutine ligada al ciclo de vida del ViewModel.
import kotlinx.coroutines.withContext // Ejecuta una operación dentro de un dispatcher concreto.
import retrofit2.HttpException // Representa respuestas HTTP fallidas lanzadas por Retrofit.
import retrofit2.Response // Representa la respuesta HTTP devuelta por Retrofit.
import java.io.IOException // Representa errores de red o lectura de la respuesta.

class QuestionarisViewModel : ViewModel() { // Declara la clase que gestiona los datos y acciones de cuestionarios.

    private val _ambitFiltrat = MutableLiveData<Ambit?>(null) // Guarda el ámbito elegido; null significa que no hay filtro.
    val ambitFiltrat: LiveData<Ambit?> = _ambitFiltrat // Expone el ámbito actual como dato observable de solo lectura.

    private val _questionaris = MutableLiveData<List<Questionari>>() // Mantiene la lista visible y permite actualizarla internamente.
    val questionaris: LiveData<List<Questionari>> = _questionaris // Expone la lista para que la interfaz pueda observar sus cambios.

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init { // Bloque de inicialización que se ejecuta al crear el ViewModel.
        actualitzaLlista() // Carga inicialmente los cuestionarios según el filtro predeterminado.
        carregarQuestionaris() // Inicia la descarga de cuestionarios al crear el ViewModel.
    } // Finaliza la inicialización de la lista.

    fun carregarQuestionaris() { // Solicita al servidor la lista de cuestionarios.
        carregarLlista(_questionaris, _error) { Api.API().llistaQuestionaris() } // Delega la petición y la publicación del resultado en el helper.
    } // Finaliza la solicitud de cuestionarios.

    private fun <T> carregarLlista( // Comparte la lógica de carga HTTP para listas dentro del ViewModel de cuestionarios.
        destinacio: MutableLiveData<List<T>>, // Recibe el LiveData en el que se publicará la lista descargada.
        error: MutableLiveData<String?>, // Recibe el LiveData que publicará un eventual error de descarga.
        peticio: suspend () -> Response<List<T>> // Recibe la petición Retrofit suspendible que devuelve una lista.
    ) { // Inicia la operación asíncrona ligada al ciclo de vida del ViewModel.
        viewModelScope.launch { // Cancela la petición automáticamente cuando se destruye el ViewModel.
            try { // Agrupa la petición y el tratamiento de la respuesta.
                val resposta = withContext(Dispatchers.IO) { peticio() } // Ejecuta la petición en el dispatcher de entrada/salida.
                if (resposta.isSuccessful) { // Comprueba si el código HTTP indica una respuesta correcta.
                    destinacio.value = resposta.body().orEmpty() // Publica los cuestionarios recibidos o una lista vacía si no hay cuerpo.
                    error.value = null // Limpia el error anterior tras una carga correcta.
                } else { // Gestiona una respuesta HTTP no satisfactoria.
                    error.value = "Error del servidor: ${resposta.code()}" // Publica el código HTTP recibido.
                } // Finaliza la comprobación de la respuesta HTTP.
            } catch (exception: CancellationException) { // Detecta la cancelación normal de la coroutine.
                throw exception // Propaga la cancelación en lugar de tratarla como un error.
            } catch (exception: HttpException) { // Captura una respuesta HTTP fallida lanzada como excepción.
                error.value = "Error del servidor: ${exception.code()}" // Publica el código HTTP de la excepción.
            } catch (exception: IOException) { // Captura fallos de conexión o lectura.
                error.value = "No s'ha pogut connectar: ${exception.message}" // Publica el detalle disponible del error de red.
            } catch (exception: JsonParseException) { // Captura errores al convertir el JSON recibido.
                error.value = "No s'ha pogut interpretar la resposta: ${exception.message}" // Informa del error de formato de respuesta.
            } // Finaliza el tratamiento de errores.
        } // Finaliza la coroutine de carga.
    } // Finaliza el helper de carga HTTP.

    fun filtrarPerAmbit(ambit: Ambit?) { // Actualiza el criterio de ámbito seleccionado.
        _ambitFiltrat.value = ambit // Publica el ámbito para que la pantalla pueda restaurar el chip marcado.
        actualitzaLlista() // Recalcula y publica la lista con el ámbito nuevo.
    } // Finaliza la actualización del filtro por ámbito.

    fun actualitzaLlista() { // Vuelve a obtener del repositorio los cuestionarios que deben mostrarse.
        val ambit = _ambitFiltrat.value // Lee el ámbito de filtro actual.
        _questionaris.value = RepositoriQuestionaris.questionaris.filter { // Filtra el repositorio y publica la lista resultante.
            ambit == null || it.ambit == ambit // Conserva todos si no hay filtro, o solo los del ámbito elegido.
        } // Finaliza la condición aplicada a cada cuestionario.
    } // Finaliza la actualización de la lista visible.

    fun eliminar(questionari: Questionari) { // Elimina el cuestionario indicado y actualiza la lista visible.
        RepositoriQuestionaris.questionaris.remove(questionari) // Pide al repositorio quitar el cuestionario de sus datos.
        actualitzaLlista() // Vuelve a filtrar los datos restantes y notifica a los observadores.
    } // Finaliza la eliminación.

    fun obtenirPerId(id: Int): Questionari? = // Busca un cuestionario y devuelve null si no existe.
        RepositoriQuestionaris.questionaris.firstOrNull { it.id == id } // Devuelve el primer elemento cuyo ID coincide.

    fun afegir(titol: String, ambit: Ambit, preguntes: List<String>) { // Crea un cuestionario nuevo con los datos recibidos.
        RepositoriQuestionaris.afegir(titol, ambit, preguntes) // Delega en el repositorio la creación y almacenamiento del cuestionario.
        actualitzaLlista() // Refresca la lista observable para que incluya el nuevo cuestionario si cumple el filtro.
    } // Finaliza la operación de alta.

    fun editar( // Actualiza los datos de un cuestionario existente.
        id: Int, // Identifica qué cuestionario debe modificarse.
        titol: String, // Recibe el nuevo título.
        ambit: Ambit, // Recibe el nuevo ámbito.
        preguntes: List<String> // Recibe la nueva lista de preguntas.
    ): Boolean { // Devuelve true si se guardó correctamente y false si no se encontró el cuestionario.
        val index = RepositoriQuestionaris.questionaris.indexOfFirst { it.id == id } // Busca la posición actual del cuestionario por su ID.
        if (index == -1) return false // Termina sin guardar si no hay ningún cuestionario con ese ID.
        val desat = RepositoriQuestionaris.editar(index, titol, ambit, preguntes) // Pide al repositorio validar la posición y actualizar los datos.
        if (desat) actualitzaLlista() // Refresca los datos observables solo si el repositorio confirmó el cambio.
        return desat // Devuelve a la interfaz el resultado de la operación.
    } // Finaliza la edición del cuestionario.
} // Finaliza la declaración de QuestionarisViewModel.
