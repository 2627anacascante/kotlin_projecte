package com.example.myapplication // Sitúa esta clase en el paquete principal, donde están los modelos, validaciones y recursos.

import androidx.lifecycle.LiveData // Permite exponer resultados observables de solo lectura a la interfaz.
import androidx.lifecycle.MutableLiveData // Permite modificar datos y notificar automáticamente a sus observadores.
import androidx.lifecycle.ViewModel // Proporciona un estado que sobrevive a cambios de configuración de la pantalla.

/**
 * ViewModel del registro.
 * Valida los seis campos con las reglas del modelo y, si todos son válidos,
 * guarda la nueva cuenta en RepositoriComptes.
 */
class RegistreViewModel : ViewModel() { // Declara la clase que contiene la lógica y el estado del registro.

    private val _errorUsuari = MutableLiveData<Int?>() // Guarda internamente el recurso del error del usuario o null si es válido.
    val errorUsuari: LiveData<Int?> = _errorUsuari // Expone el error del usuario como dato observable de solo lectura.

    private val _errorNom = MutableLiveData<Int?>() // Guarda internamente el recurso del error del nombre o null.
    val errorNom: LiveData<Int?> = _errorNom // Permite que la vista observe el error del nombre.

    private val _errorCognoms = MutableLiveData<Int?>() // Guarda internamente el recurso del error de apellidos o null.
    val errorCognoms: LiveData<Int?> = _errorCognoms // Permite que la vista observe el error de apellidos.

    private val _errorContrasenya = MutableLiveData<Int?>() // Guarda internamente el recurso del error de contraseña o null.
    val errorContrasenya: LiveData<Int?> = _errorContrasenya // Permite que la vista observe el error de contraseña.

    private val _errorTelefon = MutableLiveData<Int?>() // Guarda internamente el recurso del error telefónico o null.
    val errorTelefon: LiveData<Int?> = _errorTelefon // Permite que la vista observe el error del teléfono.

    private val _errorEmail = MutableLiveData<Int?>() // Guarda internamente el recurso del error de correo o null.
    val errorEmail: LiveData<Int?> = _errorEmail // Permite que la vista observe el error del correo.

    private val _registreCorrecte = MutableLiveData(false) // Inicializa el indicador de registro correcto como falso.
    val registreCorrecte: LiveData<Boolean> = _registreCorrecte // Expone a la vista el resultado correcto como dato observable.

    /** El fragmento llama a este método cuando se pulsa «Crear cuenta». */
    fun crearCompte( // Recibe los datos que la persona escribió en el formulario.
        usuari: String, nom: String, cognoms: String, // Recibe el usuario, el nombre y los apellidos.
        contrasenya: String, telefon: String, email: String // Recibe la contraseña, el teléfono y el correo electrónico.
    ) { // Comienza la validación y el posible almacenamiento de la cuenta.
        _errorUsuari.value = when { // Valida el usuario y publica el primer error que corresponda.
            usuari.isBlank() -> R.string.error_obligatori // Indica que el campo es obligatorio si está vacío o solo contiene espacios.
            !usuari.esUsuariValid() -> R.string.error_usuari // Indica que el formato no cumple las reglas del nombre de usuario.
            RepositoriComptes.existeix(usuari) -> R.string.error_usuari_existeix // Indica que ya hay una cuenta con ese nombre.
            else -> null // No marca error si el usuario es válido y todavía no existe.
        } // Finaliza la comprobación del usuario.
        _errorNom.value = if (nom.esNomValid()) null else R.string.error_nom // Publica null si el nombre es válido o su error si no lo es.
        _errorCognoms.value = if (cognoms.esNomValid()) null else R.string.error_nom // Valida los apellidos con la misma regla de nombre.
        _errorContrasenya.value = // Calcula y publica si la contraseña cumple las reglas.
            if (contrasenya.esContrasenyaValida()) null else R.string.error_contrasenya // Quita el error si es válida o publica el recurso correspondiente.
        _errorTelefon.value = if (telefon.esTelefonValid()) null else R.string.error_telefon // Valida el teléfono y publica el error si tiene formato incorrecto.
        _errorEmail.value = if (email.esEmailValid()) null else R.string.error_email // Valida el correo y publica el error si su formato no es válido.

        // Solo guarda la cuenta cuando la validación de todos los campos ha terminado sin errores.
        val totCorrecte = listOf( // Reúne los seis estados de error para comprobarlos en conjunto.
            _errorUsuari, _errorNom, _errorCognoms, // Incluye los resultados de usuario, nombre y apellidos.
            _errorContrasenya, _errorTelefon, _errorEmail // Incluye los resultados de contraseña, teléfono y correo.
        ).all { it.value == null } // Devuelve true solo si cada estado de error contiene null.

        if (totCorrecte) { // Continúa únicamente si todos los campos son válidos.
            RepositoriComptes.afegeix( // Delega en el repositorio la incorporación de la cuenta.
                Compte( // Construye el objeto de modelo que representa la cuenta nueva.
                    usuari = usuari, // Copia el nombre de usuario validado.
                    contrasenya = contrasenya, // Copia la contraseña validada.
                    nom = nom, // Copia el nombre validado.
                    cognoms = cognoms, // Copia los apellidos validados.
                    telefon = telefon, // Copia el teléfono validado.
                    email = email // Copia el correo validado.
                ) // Finaliza la construcción de la cuenta.
            ) // Finaliza la llamada que guarda la cuenta en el repositorio.
            _registreCorrecte.value = true // Publica que el registro terminó correctamente para que la vista navegue.
        } // Finaliza el caso de registro válido.
    } // Finaliza la validación y posible creación de cuenta.

    fun navegacioFeta() { // Consume el resultado de registro después de que la vista haya navegado.
        _registreCorrecte.value = false // Restablece el indicador para no repetir la navegación al recrear la pantalla.
    } // Finaliza el reinicio del evento de navegación.
} // Finaliza la declaración de RegistreViewModel.
