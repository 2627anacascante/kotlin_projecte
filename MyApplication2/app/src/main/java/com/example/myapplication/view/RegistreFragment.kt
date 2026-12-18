package com.example.myapplication // Sitúa el fragmento en el paquete principal de la aplicación.

import android.os.Bundle // Permite recibir el estado guardado si Android recrea esta pantalla.
import android.view.View // Proporciona el tipo de la vista raíz que se inicializa.
import android.widget.Button // Permite acceder a los botones de crear cuenta y volver al inicio de sesión.
import android.widget.Toast // Permite mostrar una confirmación breve cuando se crea la cuenta.
import androidx.fragment.app.Fragment // Proporciona la clase base para las pantallas con fragmentos.
import androidx.fragment.app.viewModels // Permite obtener un ViewModel asociado a este fragmento.
import com.google.android.material.textfield.TextInputLayout // Contiene cada campo y permite presentar sus errores.

/**
 * Pantalla de registro: envía los datos al ViewModel y presenta los errores que este devuelve.
 */
class RegistreFragment : Fragment(R.layout.fragment_registre) { // Declara la pantalla de registro y asocia su layout XML.

    private val viewModel: RegistreViewModel by viewModels() // Obtiene el ViewModel de registro de forma diferida.

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout de registro ya está creado.
        super.onViewCreated(view, savedInstanceState) // Ejecuta la inicialización estándar de la clase Fragment.

        val tilUsuari = view.findViewById<TextInputLayout>(R.id.tilUsuari) // Busca el campo de nombre de usuario.
        val tilNom = view.findViewById<TextInputLayout>(R.id.tilNom) // Busca el campo del nombre personal.
        val tilCognoms = view.findViewById<TextInputLayout>(R.id.tilCognoms) // Busca el campo de apellidos.
        val tilContrasenya = view.findViewById<TextInputLayout>(R.id.tilContrasenya) // Busca el campo de contraseña.
        val tilTelefon = view.findViewById<TextInputLayout>(R.id.tilTelefon) // Busca el campo del teléfono.
        val tilEmail = view.findViewById<TextInputLayout>(R.id.tilEmail) // Busca el campo de correo electrónico.

        // Observación de resultados: los LiveData del ViewModel actualizan los errores de los campos.
        viewModel.errorUsuari.observe(viewLifecycleOwner) { tilUsuari.mostraError(it) } // Muestra o limpia el error del nombre de usuario.
        viewModel.errorNom.observe(viewLifecycleOwner) { tilNom.mostraError(it) } // Muestra o limpia el error del nombre personal.
        viewModel.errorCognoms.observe(viewLifecycleOwner) { tilCognoms.mostraError(it) } // Muestra o limpia el error de apellidos.
        viewModel.errorContrasenya.observe(viewLifecycleOwner) { tilContrasenya.mostraError(it) } // Muestra o limpia el error de contraseña.
        viewModel.errorTelefon.observe(viewLifecycleOwner) { tilTelefon.mostraError(it) } // Muestra o limpia el error del teléfono.
        viewModel.errorEmail.observe(viewLifecycleOwner) { tilEmail.mostraError(it) } // Muestra o limpia el error del correo.

        viewModel.registreCorrecte.observe(viewLifecycleOwner) { correcte -> // Reacciona a cada resultado de registro emitido por el ViewModel.
            if (correcte) { // Continúa solamente cuando el registro se ha completado correctamente.
                viewModel.navegacioFeta() // Marca el evento como consumido para evitar repetir la navegación.
                Toast.makeText(requireContext(), R.string.compte_creat, Toast.LENGTH_SHORT).show() // Informa de que la cuenta se creó.
                navegarA(AjudaInicialFragment()) // Continúa hacia la pantalla de ayuda inicial.
            } // Termina la comprobación de registro correcto.
        } // Termina la observación del resultado del registro.

        // Acciones de la vista: envía los datos o la intención de volver al ViewModel o a la navegación.
        view.findViewById<Button>(R.id.btnCrearCompte).setOnClickListener { // Registra la acción del botón para crear una cuenta.
            viewModel.crearCompte( // Delega la validación y el proceso de registro en el ViewModel.
                usuari = tilUsuari.textEscrit().trim(), // Lee el usuario y elimina espacios al principio y al final.
                nom = tilNom.textEscrit().trim(), // Lee el nombre sin espacios exteriores.
                cognoms = tilCognoms.textEscrit().trim(), // Lee los apellidos sin espacios exteriores.
                contrasenya = tilContrasenya.textEscrit(), // Lee la contraseña sin modificar sus espacios.
                telefon = tilTelefon.textEscrit().trim(), // Lee el teléfono y elimina espacios exteriores.
                email = tilEmail.textEscrit().trim() // Lee el correo y elimina espacios exteriores.
            ) // Finaliza el envío de los datos al ViewModel.
        } // Termina el manejador del botón de crear cuenta.
        view.findViewById<Button>(R.id.btnJaTens).setOnClickListener { // Registra la acción del botón para quienes ya tienen cuenta.
            tornarEnrere() // Regresa a la pantalla anterior, normalmente el inicio de sesión.
        } // Termina el manejador del botón de volver.
    } // Finaliza la inicialización de la vista y sus acciones.
} // Finaliza la declaración de RegistreFragment.
