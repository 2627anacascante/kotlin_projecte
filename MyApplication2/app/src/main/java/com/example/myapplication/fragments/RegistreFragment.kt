package com.example.myapplication.fragments

import android.os.Bundle // Permite recibir el estado guardado si Android recrea esta pantalla.
import android.view.View // Proporciona el tipo de la vista raíz que se inicializa.
import android.widget.Button // Permite acceder a los botones de crear cuenta y volver al inicio de sesión.
import android.widget.Toast
import androidx.fragment.app.Fragment // Proporciona la clase base para las pantallas con fragmentos.
import androidx.fragment.app.activityViewModels
import com.example.myapplication.RegistreViewModel
import com.example.myapplication.R
import com.google.android.material.textfield.TextInputLayout // Contiene cada campo y permite presentar sus errores.

/**
 * Pantalla de registro: envía los datos al ViewModel y presenta los errores que este devuelve.
 */
class RegistreFragment : Fragment(R.layout.fragment_registre) { // Declara la pantalla de registro y asocia su layout XML.

    private val viewModel: RegistreViewModel by activityViewModels()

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

        // Cuando el ViewModel confirma el registro, esta pantalla decide a dónde navegar.
        viewModel.registreCorrecte.observe(viewLifecycleOwner) { correcte ->
            if (correcte) {
                viewModel.navegacioFeta()
                Toast.makeText(requireContext(), R.string.compte_creat, Toast.LENGTH_SHORT).show()
                // Substitueix el fragment actual pel nou i el guarda a la pila (backstack).
                parentFragmentManager.beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.fragmentContainerView, AjudaInicialFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }

        // Acciones de la vista: envía los datos o la intención de volver al ViewModel o a la navegación.
        view.findViewById<Button>(R.id.btnCrearCompte).setOnClickListener { // Registra la acción del botón para crear una cuenta.
            viewModel.crearCompte(
                tilUsuari.textEscrit().trim(),
                tilNom.textEscrit().trim(),
                tilCognoms.textEscrit().trim(),
                tilContrasenya.textEscrit(),
                tilTelefon.textEscrit().trim(),
                tilEmail.textEscrit().trim()
            )
        } // Termina el manejador del botón de crear cuenta.
        view.findViewById<Button>(R.id.btnJaTens).setOnClickListener { // Registra la acción del botón para quienes ya tienen cuenta.
            parentFragmentManager.popBackStack()
        } // Termina el manejador del botón de volver.
    } // Finaliza la inicialización de la vista y sus acciones.
} // Finaliza la declaración de RegistreFragment.
