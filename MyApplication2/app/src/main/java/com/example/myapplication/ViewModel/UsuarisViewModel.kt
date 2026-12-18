package com.example.myapplication // Sitúa el ViewModel con los modelos y recursos principales de la aplicación.

import androidx.lifecycle.LiveData // Permite exponer datos observables de solo lectura a las vistas.
import androidx.lifecycle.MutableLiveData // Permite cambiar datos y notificar a las vistas que los observan.
import androidx.lifecycle.ViewModel // Proporciona un estado asociado al ciclo de vida de la pantalla.
import androidx.lifecycle.viewModelScope // Ofrece coroutines que se cancelan al destruirse el ViewModel.
import com.google.gson.JsonParseException // Representa errores al convertir una respuesta JSON.
import com.example.myapplication.jsonserverdb.Api // Proporciona el servicio Retrofit de la API.
import kotlinx.coroutines.CancellationException // Permite propagar la cancelación normal de la coroutine.
import kotlinx.coroutines.Dispatchers // Proporciona dispatchers para elegir el contexto de ejecución.
import kotlinx.coroutines.launch // Inicia una coroutine ligada al ciclo de vida del ViewModel.
import kotlinx.coroutines.withContext // Ejecuta una operación dentro de un dispatcher concreto.
import retrofit2.HttpException // Representa respuestas HTTP fallidas lanzadas por Retrofit.
import retrofit2.Response // Representa la respuesta HTTP devuelta por Retrofit.
import java.io.IOException // Representa errores de red o lectura de la respuesta.

class UsuarisViewModel : ViewModel() { // Declara la clase que gestiona la lista de usuarios y el formulario de usuario.

    enum class AccioUsuari { AFEGIT, MODIFICAT, ELIMINAT, NONE } // Define los eventos posibles después de añadir, modificar o eliminar un usuario.

    data class ErrorsUsuari( // Agrupa los errores de validación que puede mostrar el formulario.
        val nom: Int? = null, // Guarda el recurso del error del nombre; null significa que es válido.
        val edat: Int? = null, // Guarda el recurso del error de edad; null significa que es válida.
        val estudis: Int? = null, // Guarda el recurso del error de estudios; null significa que son válidos.
        val ambit: Int? = null // Guarda el recurso del error de ámbito; null significa que se eligió uno.
    ) // Finaliza el modelo de errores del formulario.

    sealed class EstatFormulari { // Representa de forma excluyente los estados posibles del formulario.
        object Idle : EstatFormulari() // Indica que el formulario está inactivo o listo para editarse.
        object Desat : EstatFormulari() // Indica que el usuario se guardó correctamente.
        data class Error(val errors: ErrorsUsuari) : EstatFormulari() // Transporta los errores cuando la validación falla.
    } // Finaliza la definición de estados del formulario.

    // Estado de la lista de usuarios que se muestra en pantalla.
    private val _usuaris = MutableLiveData<List<Usuari>>() // Conserva internamente la lista filtrada y permite actualizarla.
    val usuaris: LiveData<List<Usuari>> = _usuaris // Expone la lista filtrada como dato observable de solo lectura.

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _total = MutableLiveData(0) // Guarda el número total de usuarios sin aplicar el filtro.
    val total: LiveData<Int> = _total // Expone el total a la vista para completar el resumen de resultados.

    // Eventos puntuales y estados del formulario.
    private val _accioEvent = MutableLiveData(AccioUsuari.NONE) // Inicializa el evento como ninguno para no mostrar avisos al cargar.
    val accioEvent: LiveData<AccioUsuari> = _accioEvent // Permite a la vista observar eventos sin modificarlos.

    private val _estatFormulari = MutableLiveData<EstatFormulari>(EstatFormulari.Idle) // Empieza con el formulario en estado inactivo.
    val estatFormulari: LiveData<EstatFormulari> = _estatFormulari // Expone el estado para que el fragmento muestre errores o cierre el formulario.

    private val _usuariEnEdicio = MutableLiveData<Usuari?>(null) // Guarda el usuario actual de edición o null si se crea uno nuevo.
    val usuariEnEdicio: LiveData<Usuari?> = _usuariEnEdicio // Expone el usuario cargado como dato observable de solo lectura.

    init { // Bloque de inicialización ejecutado al crear el ViewModel.
        actualitzaLlista(FiltreUsuaris()) // Carga inicialmente todos los usuarios con los criterios predeterminados.
        carregarUsuaris() // Inicia la descarga de usuarios al crear el ViewModel.
    } // Finaliza la inicialización de la lista.

    fun carregarUsuaris() { // Solicita al servidor la lista de usuarios.
        carregarLlista(_usuaris, _error) { Api.API().llistaUsuaris() } // Delega la petición y la publicación del resultado en el helper.
    } // Finaliza la solicitud de usuarios.

    private fun <T> carregarLlista( // Comparte la lógica de carga HTTP para listas dentro del ViewModel de usuarios.
        destinacio: MutableLiveData<List<T>>, // Recibe el LiveData en el que se publicará la lista descargada.
        error: MutableLiveData<String?>, // Recibe el LiveData que publicará un eventual error de descarga.
        peticio: suspend () -> Response<List<T>> // Recibe la petición Retrofit suspendible que devuelve una lista.
    ) { // Inicia la operación asíncrona ligada al ciclo de vida del ViewModel.
        viewModelScope.launch { // Cancela la petición automáticamente cuando se destruye el ViewModel.
            try { // Agrupa la petición y el tratamiento de la respuesta.
                val resposta = withContext(Dispatchers.IO) { peticio() } // Ejecuta la petición en el dispatcher de entrada/salida.
                if (resposta.isSuccessful) { // Comprueba si el código HTTP indica una respuesta correcta.
                    destinacio.value = resposta.body().orEmpty() // Publica los usuarios recibidos o una lista vacía si no hay cuerpo.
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

    /** Calcula la lista visible siempre a partir de la lista completa del repositorio. */
    fun actualitzaLlista(filtre: FiltreUsuaris) { // Recibe los criterios que deben aplicarse a la lista.
        val tots = RepositoriUsuaris.tots() // Obtiene todos los usuarios sin filtrar desde el repositorio.
        _total.value = tots.size // Publica cuántos usuarios existen en total.
        _usuaris.value = tots.filter { filtre.compleix(it) } // Filtra la lista y publica solo los usuarios que cumplen los criterios.
    } // Finaliza el recálculo de la lista visible.

    fun eliminar(usuari: Usuari, filtre: FiltreUsuaris) { // Elimina un usuario y actualiza la lista según el filtro activo.
        RepositoriUsuaris.eliminar(usuari.id) // Pide al repositorio borrar el usuario identificado por su ID.
        actualitzaLlista(filtre) // Recalcula la lista visible y el total después del borrado.
        _accioEvent.value = AccioUsuari.ELIMINAT // Publica el evento para que la interfaz muestre la confirmación correspondiente.
    } // Finaliza la operación de eliminación.

    /** Recibe null para preparar un usuario nuevo o un ID para cargar el usuario que se editará. */
    fun preparaFormulari(id: Int?) { // Prepara el estado del ViewModel para crear o editar un usuario.
        _usuariEnEdicio.value = id?.let { RepositoriUsuaris.getUsuariById(it) } // Busca el usuario si existe un ID; si no, establece null.
        _estatFormulari.value = EstatFormulari.Idle // Restablece el formulario al estado inicial.
    } // Finaliza la preparación del formulario.

    fun guardar( // Valida y guarda un usuario nuevo o los cambios de un usuario existente.
        nom: String, // Recibe el nombre que se introdujo.
        edatText: String, // Recibe la edad como texto, antes de comprobar si puede convertirse a número.
        estudis: String, // Recibe la descripción de estudios.
        ambit: Ambit?, // Recibe el ámbito elegido o null si no se seleccionó ninguno.
        filtre: FiltreUsuaris // Recibe el filtro activo para recalcular correctamente la lista al guardar.
    ) { // Comienza el proceso de validación y almacenamiento.
        val edat = edatText.toIntOrNull() // Convierte la edad a entero o devuelve null si el texto no es numérico.

        val errors = ErrorsUsuari( // Construye un objeto que contiene todos los errores detectados.
            nom = if (nom.esNomValid()) null else R.string.error_nom, // Marca el nombre como válido o asigna su recurso de error.
            edat = if (edat != null && edat in FiltreUsuaris.EDAT_MIN..FiltreUsuaris.EDAT_MAX) null // Acepta una edad numérica dentro del rango permitido.
            else R.string.error_edat, // Asigna un error si la edad falta, no es numérica o queda fuera del rango.
            estudis = if (estudis.isNotBlank()) null else R.string.error_obligatori, // Exige que el campo de estudios contenga algo más que espacios.
            ambit = if (ambit != null) null else R.string.error_ambit // Exige que se haya seleccionado un ámbito.
        ) // Finaliza la recopilación de errores.

        if (errors != ErrorsUsuari() || edat == null || ambit == null) { // Comprueba si hay errores o faltan valores necesarios para guardar.
            _estatFormulari.value = EstatFormulari.Error(errors) // Publica el estado de error y los errores de cada campo.
            return // Detiene el guardado hasta que se corrijan los datos.
        } // Finaliza la comprobación de validez.

        val original = _usuariEnEdicio.value // Comprueba si el formulario está editando a alguien o creando un usuario nuevo.
        if (original == null) { // Entra aquí cuando no había un usuario cargado para edición.
            RepositoriUsuaris.afegir(Usuari(RepositoriUsuaris.getNextId(), nom, estudis, ambit, edat)) // Crea un ID y añade el usuario validado al repositorio.
            _accioEvent.value = AccioUsuari.AFEGIT // Publica el evento de alta para que la lista muestre su aviso.
        } else { // Entra aquí cuando se está modificando un usuario existente.
            RepositoriUsuaris.modificar( // Pide al repositorio reemplazar los datos del usuario existente.
                original.copy(nom = nom, estudis = estudis, ambit = ambit, edat = edat) // Crea una copia con los campos actualizados y conserva los demás.
            ) // Finaliza la llamada de modificación.
            _accioEvent.value = AccioUsuari.MODIFICAT // Publica el evento de modificación para mostrar su aviso.
        } // Finaliza la selección entre crear o modificar.
        actualitzaLlista(filtre) // Recalcula la lista y el total conservando el filtro activo.
        _estatFormulari.value = EstatFormulari.Desat // Publica que se guardó correctamente para que la vista pueda volver a la lista.
    } // Finaliza la validación y el guardado del usuario.

    // LiveData vuelve a entregar su último valor a nuevos observadores; por eso se consumen y restablecen los eventos.
    fun resetEvent() { // Marca como consumido el evento de alta, cambio o eliminación.
        _accioEvent.value = AccioUsuari.NONE // Restablece el evento para que no se repita el aviso.
    } // Finaliza el reinicio del evento.

    fun resetEstat() { // Restablece el estado del formulario después de haber procesado el resultado.
        _estatFormulari.value = EstatFormulari.Idle // Vuelve al estado inicial para no repetir la navegación de guardado.
    } // Finaliza el reinicio del estado del formulario.
} // Finaliza la declaración de UsuarisViewModel.
