package com.example.myapplication // Sitúa el ViewModel con los modelos y recursos principales de la aplicación.

import android.app.Application
import androidx.lifecycle.LiveData // Permite exponer datos observables de solo lectura a las vistas.
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData // Permite cambiar datos y notificar a las vistas que los observan.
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

class UsuarisViewModel(application: Application) : AndroidViewModel(application) { // Gestiona usuarios y sus datos persistentes locales.

    private val dadesLocals = application.getSharedPreferences("dades_usuaris", Application.MODE_PRIVATE)

    enum class AccioUsuari { AFEGIT, MODIFICAT, ELIMINAT, NONE } // Define los eventos posibles después de añadir, modificar o eliminar un usuario.
    enum class EstatCarrega { CARREGANT, CARREGAT, ERROR }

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
    private var totsUsuaris = emptyList<Usuari>() // Mantiene la colección remota completa para filtrar y aplicar cambios.
    private var filtreActual = FiltreUsuaris() // Conserva los criterios usados al actualizar la lista visible.

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    private val _estatCarrega = MutableLiveData(EstatCarrega.CARREGANT)
    val estatCarrega: LiveData<EstatCarrega> = _estatCarrega

    private val _total = MutableLiveData(0) // Guarda el número total de usuarios sin aplicar el filtro.
    val total: LiveData<Int> = _total // Expone el total a la vista para completar el resumen de resultados.

    // Eventos puntuales y estados del formulario.
    private val _accioEvent = MutableLiveData(AccioUsuari.NONE) // Inicializa el evento como ninguno para no mostrar avisos al cargar.
    val accioEvent: LiveData<AccioUsuari> = _accioEvent // Permite a la vista observar eventos sin modificarlos.

    private val _estatFormulari = MutableLiveData<EstatFormulari>(EstatFormulari.Idle) // Empieza con el formulario en estado inactivo.
    val estatFormulari: LiveData<EstatFormulari> = _estatFormulari // Expone el estado para que el fragmento muestre errores o cierre el formulario.

    private val _usuariEnEdicio = MutableLiveData<Usuari?>(null) // Guarda el usuario actual de edición o null si se crea uno nuevo.
    val usuariEnEdicio: LiveData<Usuari?> = _usuariEnEdicio // Expone el usuario cargado como dato observable de solo lectura.
    private var idUsuariEnEdicio: Int? = null

    init { // Bloque de inicialización ejecutado al crear el ViewModel.
        actualitzaLlista(FiltreUsuaris()) // Carga inicialmente todos los usuarios con los criterios predeterminados.
        carregarUsuaris() // Inicia la descarga de usuarios al crear el ViewModel.
    } // Finaliza la inicialización de la lista.

    fun carregarUsuaris() { // Solicita al servidor la lista de usuarios.
        _estatCarrega.value = EstatCarrega.CARREGANT
        _error.value = null
        carregarLlista( // Delega la petición y trata la respuesta remota.
            _error, // Publica cualquier error que se produzca al cargar.
            _estatCarrega,
            { Api.API().llistaUsuaris() } // Define la llamada Retrofit que obtiene usuarios.
        ) { usuaris -> // Recibe la lista descargada correctamente.
            totsUsuaris = usuaris.map(::aplicarDadesLocals) // Combina los datos del servidor con intereses y perfil guardados localmente.
            actualitzaLlista(filtreActual) // Actualiza la lista visible respetando el filtro seleccionado.
            idUsuariEnEdicio?.let { id ->
                _usuariEnEdicio.value = totsUsuaris.firstOrNull { it.id == id }
            }
        } // Finaliza el tratamiento de la lista recibida.
    } // Finaliza la solicitud de usuarios.

    private fun <T> carregarLlista( // Comparte la lógica de carga HTTP para listas dentro del ViewModel de usuarios.
        error: MutableLiveData<String?>, // Recibe el LiveData que publicará un eventual error de descarga.
        estatCarrega: MutableLiveData<EstatCarrega>,
        peticio: suspend () -> Response<List<T>>, // Recibe la petición Retrofit suspendible que devuelve una lista.
        alRebre: (List<T>) -> Unit // Recibe la función que procesa la lista tras una respuesta correcta.
    ) { // Inicia la operación asíncrona ligada al ciclo de vida del ViewModel.
        viewModelScope.launch { // Cancela la petición automáticamente cuando se destruye el ViewModel.
            try { // Agrupa la petición y el tratamiento de la respuesta.
                val resposta = withContext(Dispatchers.IO) { peticio() } // Ejecuta la petición en el dispatcher de entrada/salida.
                if (resposta.isSuccessful) { // Comprueba si el código HTTP indica una respuesta correcta.
                    alRebre(resposta.body().orEmpty()) // Entrega los usuarios al ViewModel para actualizar su estado.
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
        alExit: (Response<*>) -> Unit // Recibe la acción para actualizar el estado tras una respuesta correcta.
    ) { // Inicia el trabajo ligado al ciclo de vida del ViewModel.
        viewModelScope.launch { // Cancela la petición si se destruye el ViewModel.
            try { // Agrupa la petición y el procesamiento de su respuesta.
                val resposta = withContext(Dispatchers.IO) { peticio() } // Ejecuta la petición en el dispatcher de entrada/salida.
                if (resposta.isSuccessful) { // Comprueba si la operación terminó correctamente en el servidor.
                    alExit(resposta) // Actualiza el estado local con el resultado confirmado.
                    _error.value = null // Limpia cualquier error anterior.
                } else { // Gestiona una respuesta HTTP no satisfactoria.
                    _error.value = "Error del servidor: ${resposta.code()}" // Publica el código HTTP del error.
                } // Finaliza la comprobación HTTP.
            } catch (exception: CancellationException) { // Detecta la cancelación normal de la coroutine.
                throw exception // Propaga la cancelación para no mostrarla como error.
            } catch (exception: HttpException) { // Captura respuestas HTTP fallidas lanzadas como excepción.
                _error.value = "Error del servidor: ${exception.code()}" // Publica el código HTTP de la excepción.
            } catch (exception: IOException) { // Captura errores de red o lectura.
                _error.value = "No s'ha pogut connectar: ${exception.message}" // Publica el detalle disponible del error de conexión.
            } catch (exception: JsonParseException) { // Captura errores al convertir la respuesta JSON.
                _error.value = "No s'ha pogut interpretar la resposta: ${exception.message}" // Informa del error de formato recibido.
            } // Finaliza el tratamiento de errores.
        } // Finaliza la coroutine de la operación.
    } // Finaliza la ejecución de cambios remotos.

    /** Calcula la lista visible siempre a partir de la lista completa del repositorio. */
    fun actualitzaLlista(filtre: FiltreUsuaris) { // Recibe los criterios que deben aplicarse a la lista.
        filtreActual = filtre // Conserva el filtro para reaplicarlo cuando lleguen datos remotos.
        _total.value = totsUsuaris.size // Publica cuántos usuarios existen en total.
        _usuaris.value = totsUsuaris.filter { filtre.compleix(it) } // Filtra la lista remota completa para la interfaz.
    } // Finaliza el recálculo de la lista visible.

    fun eliminar(usuari: Usuari, filtre: FiltreUsuaris) { // Elimina un usuario y actualiza la lista según el filtro activo.
        executarCanvi( // Ejecuta el borrado en el servidor antes de cambiar la lista.
            { Api.API().deleteUsuari(usuari.id) } // Envía el ID del usuario al endpoint DELETE.
        ) { // Actualiza el estado solo si el servidor confirmó el borrado.
            totsUsuaris = totsUsuaris.filterNot { it.id == usuari.id } // Quita el usuario de la colección completa.
            esborrarDadesLocals(usuari.id)
            actualitzaLlista(filtre) // Recalcula la lista visible y el total.
            _accioEvent.value = AccioUsuari.ELIMINAT // Publica el evento de eliminación.
        } // Finaliza la actualización posterior al borrado.
    } // Finaliza la operación de eliminación.

    /** Recibe null para preparar un usuario nuevo o un ID para cargar el usuario que se editará. */
    fun preparaFormulari(id: Int?, preservarEstat: Boolean = false) { // Prepara el estado del ViewModel para crear o editar un usuario.
        val haCanviatMode = idUsuariEnEdicio != id
        idUsuariEnEdicio = id
        _usuariEnEdicio.value = id?.let { userId ->
            totsUsuaris.firstOrNull { it.id == userId }?.let(::aplicarDadesLocals)
        }
        _error.value = null
        if (haCanviatMode || !preservarEstat) _estatFormulari.value = EstatFormulari.Idle
    } // Finaliza la preparación del formulario.

    fun guardar( // Valida y guarda un usuario nuevo o los cambios de un usuario existente.
        nom: String, // Recibe el nombre que se introdujo.
        edatText: String, // Recibe la edad como texto, antes de comprobar si puede convertirse a número.
        estudis: String, // Recibe la descripción de estudios.
        interessos: String,
        perfil: String,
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

        val editId = idUsuariEnEdicio
        val original = _usuariEnEdicio.value
        if (editId != null && original == null) {
            _error.value = if (_estatCarrega.value == EstatCarrega.CARREGANT) {
                "Espera que acabin de carregar-se les dades abans de desar."
            } else {
                "Aquest usuari ja no està disponible o no s'ha pogut carregar."
            }
            return
        }
        val usuari = original?.copy(
            nom = nom,
            estudis = estudis,
            ambit = ambit,
            edat = edat,
            interessos = interessos,
            perfil = perfil
        ) ?: Usuari(
            (totsUsuaris.maxOfOrNull { it.id } ?: 0) + 1,
            nom,
            estudis,
            ambit,
            edat,
            interessos,
            perfil
        )
        guardarDadesLocals(usuari)
        executarCanvi( // Envía los datos validados al servidor.
            { if (editId == null) Api.API().afegirUsuari(usuari) else Api.API().updateUsuari(editId, usuari) } // Selecciona POST para alta o PUT para modificación.
        ) { resposta -> // Actualiza los datos y el formulario cuando el servidor confirma la operación.
            val usuariDesat = (resposta.body() as? Usuari)?.copy(
                interessos = interessos,
                perfil = perfil
            ) ?: usuari
            guardarDadesLocals(usuariDesat)
            totsUsuaris = if (editId == null) totsUsuaris + usuariDesat // Añade el usuario nuevo a la lista completa.
            else totsUsuaris.map { if (it.id == usuariDesat.id) usuariDesat else it } // Sustituye el usuario modificado por su versión actualizada.
            actualitzaLlista(filtre) // Recalcula la lista y el total conservando el filtro activo.
            _accioEvent.value = if (editId == null) AccioUsuari.AFEGIT else AccioUsuari.MODIFICAT // Publica el evento correspondiente.
            _estatFormulari.value = EstatFormulari.Desat // Indica que el guardado remoto terminó correctamente.
        } // Finaliza el procesamiento del guardado confirmado.
    } // Finaliza la validación y el guardado del usuario.

    // LiveData vuelve a entregar su último valor a nuevos observadores; por eso se consumen y restablecen los eventos.
    fun resetEvent() { // Marca como consumido el evento de alta, cambio o eliminación.
        _accioEvent.value = AccioUsuari.NONE // Restablece el evento para que no se repita el aviso.
    } // Finaliza el reinicio del evento.

    fun resetEstat() { // Restablece el estado del formulario después de haber procesado el resultado.
        _estatFormulari.value = EstatFormulari.Idle // Vuelve al estado inicial para no repetir la navegación de guardado.
    } // Finaliza el reinicio del estado del formulario.

    private fun aplicarDadesLocals(usuari: Usuari): Usuari = usuari.copy(
        interessos = dadesLocals.getString(clau(usuari.id, "interessos"), usuari.interessos.orEmpty()),
        perfil = dadesLocals.getString(clau(usuari.id, "perfil"), usuari.perfil.orEmpty())
    )

    private fun guardarDadesLocals(usuari: Usuari) {
        dadesLocals.edit()
            .putString(clau(usuari.id, "interessos"), usuari.interessos.orEmpty())
            .putString(clau(usuari.id, "perfil"), usuari.perfil.orEmpty())
            .apply()
    }

    private fun esborrarDadesLocals(id: Int) {
        dadesLocals.edit()
            .remove(clau(id, "interessos"))
            .remove(clau(id, "perfil"))
            .apply()
    }

    private fun clau(id: Int, camp: String) = "usuari_${id}_$camp"
} // Finaliza la declaración de UsuarisViewModel.
