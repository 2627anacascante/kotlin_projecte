package com.example.myapplication.viewmodel // Agrupa el ViewModel con los componentes que gestionan estado de presentación.

import androidx.lifecycle.LiveData // Permite exponer datos observables de solo lectura a las vistas.
import androidx.lifecycle.MutableLiveData // Permite modificar datos y notificar a sus observadores.
import androidx.lifecycle.ViewModel // Proporciona un estado que sobrevive a cambios de configuración.
import androidx.lifecycle.viewModelScope // Ofrece coroutines que se cancelan al destruirse el ViewModel.
import com.google.gson.JsonParseException // Representa errores al convertir una respuesta JSON.
import com.example.myapplication.Ambit // Importa el tipo que representa el ámbito de un cuestionario.
import com.example.myapplication.Questionari // Importa el modelo de datos de cada cuestionario.
import com.example.myapplication.jsonserverdb.Api // Proporciona el servicio Retrofit de la API.
import kotlinx.coroutines.CancellationException // Permite propagar la cancelación normal de la coroutine.
import kotlinx.coroutines.Dispatchers // Proporciona dispatchers para elegir el contexto de ejecución.
import kotlinx.coroutines.launch // Inicia una coroutine ligada al ciclo de vida del ViewModel.
import kotlinx.coroutines.withContext // Ejecuta una operación dentro de un dispatcher concreto.
import retrofit2.HttpException // Representa respuestas HTTP fallidas lanzadas por Retrofit.
import retrofit2.Response // Representa la respuesta HTTP devuelta por Retrofit.
import java.io.IOException // Representa errores de red o lectura de la respuesta.

class QuestionarisViewModel : ViewModel() { // Declara la clase que gestiona los datos y acciones de cuestionarios.

    enum class EstatCarrega { CARREGANT, CARREGAT, ERROR }

    private val _ambitFiltrat = MutableLiveData<Ambit?>(null) // Guarda el ámbito elegido; null significa que no hay filtro.
    val ambitFiltrat: LiveData<Ambit?> = _ambitFiltrat // Expone el ámbito actual como dato observable de solo lectura.

    private val _questionaris = MutableLiveData<List<Questionari>>() // Mantiene la lista visible y permite actualizarla internamente.
    val questionaris: LiveData<List<Questionari>> = _questionaris // Expone la lista para que la interfaz pueda observar sus cambios.
    private var totsQuestionaris = emptyList<Questionari>() // Conserva la colección remota completa para filtrar y modificar.

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    private val _estatCarrega = MutableLiveData(EstatCarrega.CARREGANT)
    val estatCarrega: LiveData<EstatCarrega> = _estatCarrega

    init { // Bloque de inicialización que se ejecuta al crear el ViewModel.
        actualitzaLlista() // Carga inicialmente los cuestionarios según el filtro predeterminado.
        carregarQuestionaris() // Inicia la descarga de cuestionarios al crear el ViewModel.
    } // Finaliza la inicialización de la lista.

    fun carregarQuestionaris() { // Solicita al servidor la lista de cuestionarios.
        _estatCarrega.value = EstatCarrega.CARREGANT
        _error.value = null
        carregarLlista( // Delega la petición y el procesamiento de su respuesta.
            _error, // Publica cualquier error que se produzca al cargar.
            _estatCarrega,
            { Api.API().llistaQuestionaris() } // Define la llamada Retrofit para obtener los cuestionarios.
        ) { questionaris -> // Recibe la lista descargada correctamente.
            totsQuestionaris = questionaris // Guarda la lista completa recibida del servidor.
            actualitzaLlista() // Actualiza la lista visible aplicando el filtro de ámbito actual.
        } // Finaliza el tratamiento de la respuesta.
    } // Finaliza la solicitud de cuestionarios.

    private fun <T> carregarLlista( // Comparte la lógica de carga HTTP para listas dentro del ViewModel de cuestionarios.
        error: MutableLiveData<String?>, // Recibe el LiveData que publicará un eventual error de descarga.
        estatCarrega: MutableLiveData<EstatCarrega>,
        peticio: suspend () -> Response<List<T>>, // Recibe la petición Retrofit suspendible que devuelve una lista.
        alRebre: (List<T>) -> Unit // Recibe la función que procesa la lista tras una respuesta correcta.
    ) { // Inicia la operación asíncrona ligada al ciclo de vida del ViewModel.
        viewModelScope.launch { // Cancela la petición automáticamente cuando se destruye el ViewModel.
            try { // Agrupa la petición y el tratamiento de la respuesta.
                val resposta = withContext(Dispatchers.IO) { peticio() } // Ejecuta la petición en el dispatcher de entrada/salida.
                if (resposta.isSuccessful) { // Comprueba si el código HTTP indica una respuesta correcta.
                    alRebre(resposta.body().orEmpty()) // Entrega los cuestionarios al ViewModel para actualizar su estado.
                    error.value = null // Limpia el error anterior tras una carga correcta.
                    estatCarrega.value = EstatCarrega.CARREGAT
                } else { // Gestiona una respuesta HTTP no satisfactoria.
                    error.value = "Error del servidor: ${resposta.code()}" // Publica el código HTTP recibido.
                    estatCarrega.value = EstatCarrega.ERROR
                } // Finaliza la comprobación de la respuesta HTTP.
            } catch (exception: CancellationException) { // Detecta la cancelación normal de la coroutine.
                throw exception // Propaga la cancelación en lugar de tratarla como un error.
            } catch (exception: HttpException) { // Captura una respuesta HTTP fallida lanzada como excepción.
                error.value = "Error del servidor: ${exception.code()}" // Publica el código HTTP de la excepción.
                estatCarrega.value = EstatCarrega.ERROR
            } catch (exception: IOException) { // Captura fallos de conexión o lectura.
                error.value = "No s'ha pogut connectar: ${exception.message}" // Publica el detalle disponible del error de red.
                estatCarrega.value = EstatCarrega.ERROR
            } catch (exception: JsonParseException) { // Captura errores al convertir el JSON recibido.
                error.value = "No s'ha pogut interpretar la resposta: ${exception.message}" // Informa del error de formato de respuesta.
                estatCarrega.value = EstatCarrega.ERROR
            } // Finaliza el tratamiento de errores.
        } // Finaliza la coroutine de carga.
    } // Finaliza el helper de carga HTTP.

    private fun executarCanvi( // Ejecuta una operación de creación, modificación o eliminación en el servidor.
        peticio: suspend () -> Response<*>, // Recibe la llamada Retrofit para la operación solicitada.
        alExit: (Response<*>) -> Unit, // Recibe la acción para actualizar el estado tras una respuesta correcta.
        alAcabar: (Boolean) -> Unit // Notifica a la interfaz si la operación terminó correctamente.
    ) { // Inicia el trabajo ligado al ciclo de vida del ViewModel.
        viewModelScope.launch { // Cancela la petición si se destruye el ViewModel.
            try { // Agrupa la petición y el procesamiento de su respuesta.
                val resposta = withContext(Dispatchers.IO) { peticio() } // Ejecuta la petición en el dispatcher de entrada/salida.
                if (resposta.isSuccessful) { // Comprueba si la operación terminó correctamente en el servidor.
                    alExit(resposta) // Actualiza el estado local con el resultado confirmado.
                    _error.value = null // Limpia cualquier error anterior.
                    alAcabar(true) // Informa a la interfaz de que el cambio se guardó.
                } else { // Gestiona una respuesta HTTP no satisfactoria.
                    _error.value = "Error del servidor: ${resposta.code()}" // Publica el código HTTP del error.
                    alAcabar(false) // Informa a la interfaz de que la operación no se completó.
                } // Finaliza la comprobación HTTP.
            } catch (exception: CancellationException) { // Detecta la cancelación normal de la coroutine.
                throw exception // Propaga la cancelación para no mostrarla como error.
            } catch (exception: HttpException) { // Captura respuestas HTTP fallidas lanzadas como excepción.
                _error.value = "Error del servidor: ${exception.code()}" // Publica el código HTTP de la excepción.
                alAcabar(false) // Notifica el fallo a la interfaz.
            } catch (exception: IOException) { // Captura errores de red o lectura.
                _error.value = "No s'ha pogut connectar: ${exception.message}" // Publica el detalle disponible del error de conexión.
                alAcabar(false) // Notifica el fallo a la interfaz.
            } catch (exception: JsonParseException) { // Captura errores al convertir la respuesta JSON.
                _error.value = "No s'ha pogut interpretar la resposta: ${exception.message}" // Informa del error de formato recibido.
                alAcabar(false) // Notifica el fallo a la interfaz.
            } // Finaliza el tratamiento de errores.
        } // Finaliza la coroutine de la operación.
    } // Finaliza la ejecución de cambios remotos.

    fun filtrarPerAmbit(ambit: Ambit?) { // Actualiza el criterio de ámbito seleccionado.
        _ambitFiltrat.value = ambit // Publica el ámbito para que la pantalla pueda restaurar el chip marcado.
        actualitzaLlista() // Recalcula y publica la lista con el ámbito nuevo.
    } // Finaliza la actualización del filtro por ámbito.

    fun actualitzaLlista() { // Vuelve a obtener del repositorio los cuestionarios que deben mostrarse.
        val ambit = _ambitFiltrat.value // Lee el ámbito de filtro actual.
        _questionaris.value = totsQuestionaris.filter { // Filtra la colección remota y publica la lista resultante.
            ambit == null || it.ambit == ambit // Conserva todos si no hay filtro, o solo los del ámbito elegido.
        } // Finaliza la condición aplicada a cada cuestionario.
    } // Finaliza la actualización de la lista visible.

    fun eliminar(questionari: Questionari, alAcabar: (Boolean) -> Unit = {}) { // Elimina el cuestionario remoto y actualiza la lista si tiene éxito.
        executarCanvi( // Ejecuta el borrado en el servidor antes de modificar el estado.
            { Api.API().deleteQuestionari(questionari.id) }, // Envía el ID al endpoint DELETE.
            { // Actualiza la lista solo tras la confirmación del servidor.
                totsQuestionaris = totsQuestionaris.filterNot { it.id == questionari.id } // Quita el cuestionario eliminado.
                actualitzaLlista() // Reaplica el filtro y publica la lista visible.
            },
            alAcabar // Devuelve el resultado de la operación a la interfaz.
        )
    } // Finaliza la eliminación.

    fun obtenirPerId(id: Int): Questionari? = // Busca un cuestionario y devuelve null si no existe.
        totsQuestionaris.firstOrNull { it.id == id } // Devuelve el primer cuestionario remoto cuyo ID coincide.

    fun afegir(titol: String, ambit: Ambit, preguntes: List<String>, alAcabar: (Boolean) -> Unit = {}) { // Crea un cuestionario en el servidor.
        val questionari = Questionari( // Construye el modelo que se enviará en la petición.
            (totsQuestionaris.maxOfOrNull { it.id } ?: 0) + 1, // Calcula el siguiente ID disponible.
            titol, // Asigna el título recibido del formulario.
            preguntes.size, // Guarda el número de preguntas recibidas.
            ambit, // Asigna el ámbito seleccionado.
            preguntes.toList() // Copia el contenido de preguntas para evitar referencias mutables externas.
        ) // Finaliza la creación del modelo.
        executarCanvi( // Envía el cuestionario al servidor.
            { Api.API().afegirQuestionari(questionari) }, // Ejecuta el POST de creación.
            { resposta -> // Actualiza la lista con el cuestionario confirmado por el servidor.
                val desat = (resposta.body() as? Questionari) ?: questionari // Usa la respuesta del servidor o el modelo enviado si no hay cuerpo.
                totsQuestionaris = totsQuestionaris + desat // Añade el cuestionario a la colección completa.
                actualitzaLlista() // Reaplica el filtro para que la lista visible se actualice.
            },
            alAcabar // Devuelve el resultado de la operación a la interfaz.
        )
    } // Finaliza la operación de alta.

    fun editar( // Actualiza los datos de un cuestionario existente.
        id: Int, // Identifica qué cuestionario debe modificarse.
        titol: String, // Recibe el nuevo título.
        ambit: Ambit, // Recibe el nuevo ámbito.
        preguntes: List<String>, // Recibe la nueva lista de preguntas.
        alAcabar: (Boolean) -> Unit // Recibe el resultado asíncrono de la operación.
    ) { // Actualiza el cuestionario identificado en el servidor.
        val original = obtenirPerId(id) // Busca el cuestionario existente para conservar sus datos identificadores.
        if (original == null) { // Comprueba si el ID ya no está disponible.
            _error.value = "El cuestionario ya no existe." // Informa de que no se puede actualizar un elemento inexistente.
            alAcabar(false) // Comunica el fallo inmediatamente.
            return // Evita enviar una petición de actualización inválida.
        } // Finaliza la comprobación de existencia.
        val questionari = original.copy( // Crea el modelo actualizado manteniendo el identificador original.
            titol = titol, // Actualiza el título.
            preguntes = preguntes.size, // Actualiza el número de preguntas.
            ambit = ambit, // Actualiza el ámbito.
            contingutPreguntes = preguntes.toList() // Actualiza el contenido de las preguntas.
        ) // Finaliza la copia actualizada.
        executarCanvi( // Envía el cuestionario actualizado al servidor.
            { Api.API().updateQuestionari(id, questionari) }, // Ejecuta el PUT para el ID seleccionado.
            { resposta -> // Sustituye la versión local tras la confirmación del servidor.
                val desat = (resposta.body() as? Questionari) ?: questionari // Usa el elemento devuelto o el enviado cuando no haya cuerpo.
                totsQuestionaris = totsQuestionaris.map { if (it.id == id) desat else it } // Reemplaza el elemento actualizado.
                actualitzaLlista() // Reaplica el filtro para publicar el resultado.
            },
            alAcabar // Devuelve el resultado de la operación a la interfaz.
        )
    } // Finaliza la edición del cuestionario.
} // Finaliza la declaración de QuestionarisViewModel.
//metodo guardar en DesarQuestionari