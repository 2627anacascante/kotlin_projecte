package com.example.myapplication.viewmodel // Agrupa el ViewModel con los componentes que gestionan estado de presentación.

import androidx.lifecycle.LiveData // Permite exponer datos observables de solo lectura a las vistas.
import androidx.lifecycle.MutableLiveData // Permite modificar datos y notificar a sus observadores.
import androidx.lifecycle.ViewModel // Proporciona un estado que sobrevive a cambios de configuración.
import com.example.myapplication.Ambit // Importa el tipo que representa el ámbito de un cuestionario.
import com.example.myapplication.Questionari // Importa el modelo de datos de cada cuestionario.
import com.example.myapplication.jsonserverdb.Api // Proporciona el servicio Retrofit de la API.
import com.example.myapplication.model.EstatCarrega

class QuestionarisViewModel : ViewModel() { // Declara la clase que gestiona los datos y acciones de cuestionarios.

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
            _error,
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
            _error,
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
            _error,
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