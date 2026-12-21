package com.example.myapplication.fragments

import android.os.Bundle // Permite recibir el estado guardado si Android recrea la pantalla.
import android.view.View // Proporciona el tipo de la vista raíz que se inicializa.
import android.widget.Button // Permite acceder a los botones de iniciar sesión y registrarse.
import androidx.fragment.app.Fragment // Proporciona la clase base para las pantallas con fragmentos.
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.activityViewModels
import com.example.myapplication.LoginViewModel
import com.example.myapplication.R
import com.google.android.material.textfield.TextInputLayout // Contiene cada campo de texto y permite mostrar errores.

/**
 * VIEW del Login. Només fa dues coses:
 *  1) Avisa el ViewModel quan l'usuari prem un botó.
 *  2) Observa els LiveData del ViewModel i pinta el que hi arriba.
 */
class LoginFragment : Fragment(R.layout.fragment_login) { // Declara el fragmento y asocia su layout XML.

    private val viewModel: LoginViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout ya está creado.
        super.onViewCreated(view, savedInstanceState) // Ejecuta la inicialización estándar de Fragment.

        val tilUsuari = view.findViewById<TextInputLayout>(R.id.tilUsuari) // Busca el campo de nombre de usuario.
        val tilContrasenya = view.findViewById<TextInputLayout>(R.id.tilContrasenya) // Busca el campo de contraseña.

        // Observación de datos: refleja en la interfaz los cambios publicados por el ViewModel.
        viewModel.errorUsuari.observe(viewLifecycleOwner) { error -> // Observa el error de usuario mientras vive la vista.
            tilUsuari.mostraError(error) // Muestra o elimina el error asociado al campo de usuario.
        } // Termina la observación del error de usuario.
        viewModel.errorContrasenya.observe(viewLifecycleOwner) { error -> // Observa el error de contraseña mientras vive la vista.
            tilContrasenya.mostraError(error) // Muestra o elimina el error asociado al campo de contraseña.
        } // Termina la observación del error de contraseña.

        // Cuando el ViewModel confirma el login, esta pantalla decide a dónde navegar.
        viewModel.loginCorrecte.observe(viewLifecycleOwner) { correcte ->
            if (correcte) {
                viewModel.navegacioFeta()
                // Destí de primer nivell: buida la pila i carrega el fragment (sense tornar enrere).
                parentFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
                parentFragmentManager.beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.fragmentContainerView, UsuarisFragment())
                    .commit()
            }
        }

        // Acciones de la vista: envía al ViewModel las interacciones realizadas por la persona usuaria.
        view.findViewById<Button>(R.id.btnEntrar).setOnClickListener { // Registra la acción del botón para iniciar sesión.
            viewModel.entrar(tilUsuari.textEscrit().trim(), tilContrasenya.textEscrit())
        } // Termina la acción del botón de iniciar sesión.
        view.findViewById<Button>(R.id.btnRegistre).setOnClickListener { // Registra la acción del botón para abrir el registro.
            parentFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, RegistreFragment())
                .addToBackStack(null)
                .commit()
        } // Termina la acción del botón de registro.
    } // Finaliza la inicialización e interconexión de la vista.
} // Finaliza la declaración de LoginFragment.
