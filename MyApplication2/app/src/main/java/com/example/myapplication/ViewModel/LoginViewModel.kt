package com.example.myapplication // Sitúa esta clase en el paquete principal, donde se definen sus modelos y recursos.

import androidx.lifecycle.LiveData // Permite exponer resultados observables de solo lectura al fragmento.
import androidx.lifecycle.MutableLiveData // Permite modificar datos y notificar a quienes los observan.
import androidx.lifecycle.ViewModel // Proporciona un estado que sobrevive a cambios de configuración de la pantalla.

/**
 * ViewModel del inicio de sesión.
 * Recibe las credenciales, valida los campos y publica los resultados para la vista.
 * No accede directamente a las vistas; el fragmento observa estos datos y los presenta.
 */
class LoginViewModel : ViewModel() { // Declara la clase que contiene el estado y la lógica del inicio de sesión.

    // Guarda el recurso del error del usuario o null cuando el campo es válido.
    private val _errorUsuari = MutableLiveData<Int?>() // Crea un dato modificable internamente que contiene un ID de recurso nullable.
    val errorUsuari: LiveData<Int?> = _errorUsuari // Expone el error como dato de solo lectura para el fragmento.

    // Guarda el recurso del error de contraseña o null cuando el campo es válido.
    private val _errorContrasenya = MutableLiveData<Int?>() // Crea el estado modificable del error de contraseña.
    val errorContrasenya: LiveData<Int?> = _errorContrasenya // Permite al fragmento observar el error sin modificarlo.

    // Vale true cuando las credenciales son correctas y la pantalla debe navegar.
    private val _loginCorrecte = MutableLiveData(false) // Inicializa el resultado del inicio de sesión como incorrecto.
    val loginCorrecte: LiveData<Boolean> = _loginCorrecte // Expone el resultado como dato observable de solo lectura.

    /** El fragmento llama a este método cuando la persona pulsa «Entrar». */
    fun entrar(usuari: String, contrasenya: String) { // Recibe el nombre de usuario y la contraseña introducidos.
        _errorUsuari.value = when { // Calcula y publica el error que corresponda al campo de usuario.
            usuari.isBlank() -> R.string.error_obligatori // Indica que el campo es obligatorio si solo contiene espacios o está vacío.
            !usuari.esUsuariValid() -> R.string.error_usuari // Indica que el formato del nombre de usuario no cumple las reglas.
            else -> null // No publica error cuando el nombre de usuario es válido.
        } // Finaliza la validación del nombre de usuario.
        _errorContrasenya.value = // Calcula y publica si falta la contraseña.
            if (contrasenya.isBlank()) R.string.error_obligatori else null // Marca como obligatorio el campo vacío; en otro caso lo deja sin error.

        // Si algún campo no es válido, no se comprueban las credenciales.
        if (_errorUsuari.value != null || _errorContrasenya.value != null) return // Termina el método mientras haya errores de validación.

        // Consulta al repositorio si el usuario y la contraseña coinciden.
        if (RepositoriComptes.credencialsCorrectes(usuari, contrasenya)) { // Comprueba las credenciales con la capa de datos.
            _loginCorrecte.value = true // Publica que el acceso es correcto para que el fragmento pueda navegar.
        } else { // Ejecuta esta rama si las credenciales no coinciden.
            _errorContrasenya.value = R.string.error_credencials // Publica el mensaje de error de credenciales para mostrarlo en el campo.
        } // Finaliza el tratamiento del resultado de autenticación.
    } // Finaliza el proceso de validación e inicio de sesión.

    /** Se llama después de navegar para que el evento no se repita al recrear la pantalla. */
    fun navegacioFeta() { // Consume el resultado de navegación después de que el fragmento lo haya gestionado.
        _loginCorrecte.value = false // Restablece el indicador para evitar repetir la navegación.
    } // Finaliza el reinicio del evento de navegación.
} // Finaliza la declaración de LoginViewModel.
