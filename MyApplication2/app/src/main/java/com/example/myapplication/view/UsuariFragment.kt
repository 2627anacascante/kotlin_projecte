package com.example.myapplication // Sitúa este fragmento en el paquete principal, donde están los modelos y recursos.

import android.os.Bundle // Permite recuperar el estado guardado cuando Android recrea la pantalla.
import android.view.View // Representa la vista raíz y permite buscar controles del layout.
import android.view.accessibility.AccessibilityNodeInfo // Proporciona la acción para mover el foco accesible de TalkBack.
import android.widget.Button // Permite enlazar los botones de guardar y crear cuestionario.
import android.widget.TextView // Permite mostrar el mensaje de error del ámbito.
import android.widget.Toast
import androidx.core.os.bundleOf // Construye argumentos para abrir este fragmento en modo edición.
import androidx.core.view.isVisible // Proporciona una propiedad sencilla para mostrar u ocultar vistas.
import androidx.fragment.app.Fragment // Proporciona la clase base para las pantallas con fragmentos.
import androidx.fragment.app.activityViewModels // Permite compartir ViewModels entre fragmentos de la actividad.
import com.example.myapplication.viewmodel.FiltreViewModel // Proporciona el filtro actual que se conserva al volver a la lista.
import com.google.android.material.appbar.MaterialToolbar // Representa la barra superior con el título y la flecha de regreso.
import com.google.android.material.chip.ChipGroup // Permite seleccionar el ámbito del usuario.
import com.google.android.material.textfield.TextInputLayout // Contiene campos de texto y permite presentar errores de validación.

class UsuariFragment : Fragment(R.layout.fragment_usuari) { // Declara la pantalla de usuario y asocia su layout XML.

    private val viewModel: UsuarisViewModel by activityViewModels() // Obtiene el ViewModel compartido que gestiona los usuarios y su formulario.
    private val filtreViewModel: FiltreViewModel by activityViewModels() // Obtiene el ViewModel compartido que conserva los criterios del filtro.

    private lateinit var barra: MaterialToolbar // Referencia a la barra superior, que se inicializa al crear la vista.
    private lateinit var tilNom: TextInputLayout // Referencia al campo para escribir el nombre.
    private lateinit var tilEdat: TextInputLayout // Referencia al campo para escribir la edad.
    private lateinit var tilEstudis: TextInputLayout // Referencia al campo para escribir los estudios.
    private lateinit var tilInteressos: TextInputLayout
    private lateinit var tilPerfil: TextInputLayout
    private lateinit var chipsAmbit: ChipGroup // Referencia al grupo de opciones de ámbito.
    private lateinit var txtErrorAmbit: TextView // Referencia al texto que informa de un ámbito no seleccionado.
    private lateinit var btnGuardar: Button // Referencia al botón para guardar los datos.

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout ya está creado.
        super.onViewCreated(view, savedInstanceState) // Ejecuta la inicialización estándar de Fragment.
        configurarFletxaEnrere(view) // Configura la flecha de la barra superior para volver a la pantalla previa.
        initComponents(view) // Busca y guarda las referencias a los controles del layout.

        // Si no hay ID en los argumentos, el formulario corresponde a un usuario nuevo.
        val id = arguments?.getInt(ARG_ID, SENSE_ID)?.takeIf { it != SENSE_ID } // Lee el ID y convierte el valor centinela en null.

        viewModel.preparaFormulari(id, preservarEstat = savedInstanceState != null)
        if (savedInstanceState == null) omplirCamps(viewModel.usuariEnEdicio.value)
        barra.title = getString(if (id == null) R.string.titol_nou_usuari else R.string.titol_editar_usuari) // Muestra un título distinto según se cree o edite.

        setupListeners() // Conecta las acciones de los botones con la lógica correspondiente.
        observeViewModel() // Observa el estado del formulario para mostrar errores o volver tras guardar.
        if (savedInstanceState == null) {
            var campsOmplerts = viewModel.usuariEnEdicio.value != null
            viewModel.usuariEnEdicio.observe(viewLifecycleOwner) { usuari ->
                if (usuari != null && !campsOmplerts) {
                    val formulariEsBuit = tilNom.textEscrit().isBlank() &&
                        tilEdat.textEscrit().isBlank() &&
                        tilEstudis.textEscrit().isBlank() &&
                        chipsAmbit.checkedChipId == View.NO_ID
                    if (formulariEsBuit) omplirCamps(usuari)
                    campsOmplerts = true
                }
            }
        }
    } // Finaliza la inicialización de la vista.

    private fun initComponents(view: View) { // Busca los controles del XML y los guarda en las propiedades de la clase.
        barra = view.findViewById(R.id.barra) // Obtiene la barra superior del formulario.
        tilNom = view.findViewById(R.id.tilNom) // Obtiene el campo del nombre.
        tilEdat = view.findViewById(R.id.tilEdat) // Obtiene el campo de la edad.
        tilEstudis = view.findViewById(R.id.tilEstudis) // Obtiene el campo de los estudios.
        tilInteressos = view.findViewById(R.id.tilInteressos)
        tilPerfil = view.findViewById(R.id.tilPerfil)
        chipsAmbit = view.findViewById(R.id.chipsAmbit) // Obtiene el selector de ámbito.
        txtErrorAmbit = view.findViewById(R.id.txtErrorAmbit) // Obtiene el texto de error del ámbito.
        btnGuardar = view.findViewById(R.id.btnGuardar) // Obtiene el botón para guardar el usuario.
    } // Finaliza la búsqueda y asignación de los controles.

    private fun omplirCamps(usuari: Usuari?) { // Rellena el formulario con los datos recibidos, si se está editando.
        if (usuari == null) return // Si no hay usuario existente, conserva vacíos los campos para crear uno nuevo.
        tilNom.editText?.setText(usuari.nom) // Muestra el nombre guardado si existe el campo de texto interno.
        tilEdat.editText?.setText(usuari.edat.toString()) // Convierte la edad a texto y la muestra en el formulario.
        tilEstudis.editText?.setText(usuari.estudis) // Muestra los estudios guardados.
        tilInteressos.editText?.setText(usuari.interessos.orEmpty())
        tilPerfil.editText?.setText(usuari.perfil.orEmpty())
        chipsAmbit.marcaAmbit(usuari.ambit) // Marca el ámbito asociado al usuario.
    } // Finaliza la carga de datos del usuario en el formulario.

    private fun setupListeners() { // Configura las acciones de los botones de esta pantalla.
        view?.findViewById<Button>(R.id.btnCrearQuestionari)?.setOnClickListener { // Busca el botón opcional y escucha si se pulsa.
            navegarA(FormulariQuestionariFragment.nou()) // Abre el formulario compartido para crear un cuestionario nuevo.
        } // Finaliza el manejador del botón para crear un cuestionario.

        btnGuardar.setOnClickListener { // Registra la acción que se ejecuta al pulsar Guardar.
            viewModel.guardar( // Delega la validación y el guardado del usuario en el ViewModel.
                nom = tilNom.textEscrit().trim(), // Lee el nombre y elimina espacios sobrantes al principio y al final.
                edatText = tilEdat.textEscrit().trim(), // Lee la edad como texto y elimina espacios exteriores.
                estudis = tilEstudis.textEscrit().trim(), // Lee los estudios y elimina espacios exteriores.
                interessos = tilInteressos.textEscrit().trim(),
                perfil = tilPerfil.textEscrit().trim(),
                ambit = chipsAmbit.ambitMarcat(), // Obtiene el ámbito elegido o null si no se ha seleccionado ninguno.
                filtre = filtreViewModel.filtre.value ?: FiltreUsuaris() // Pasa el filtro activo o usa los criterios predeterminados.
            ) // Finaliza la llamada de guardado al ViewModel.
        } // Finaliza el manejador del botón Guardar.
    } // Finaliza la configuración de los listeners.

    private fun observeViewModel() { // Observa los cambios de estado del formulario publicados por el ViewModel.
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
        }
        viewModel.estatFormulari.observe(viewLifecycleOwner) { estat -> // Recibe cada estado mientras la vista de este fragmento esté activa.
            when (estat) { // Decide qué hacer según el estado publicado.
                is UsuarisViewModel.EstatFormulari.Idle -> mostraErrors(UsuarisViewModel.ErrorsUsuari()) // En estado inicial limpia los mensajes de error.
                is UsuarisViewModel.EstatFormulari.Error -> { // En estado de error presenta los errores de validación.
                    mostraErrors(estat.errors) // Actualiza los campos y el mensaje de ámbito con los errores recibidos.
                    enfocaPrimerError(estat.errors) // Mueve el foco al primer dato inválido para facilitar su corrección.
                } // Finaliza el tratamiento del estado de error.
                is UsuarisViewModel.EstatFormulari.Desat -> { // En estado guardado, termina el formulario.
                    viewModel.resetEstat() // Restablece el estado para que el evento no se repita al volver a observarlo.
                    tornarEnrere() // Regresa a la lista; esta muestra el mensaje de confirmación.
                } // Finaliza el tratamiento del guardado correcto.
            } // Finaliza la selección del estado.
        } // Finaliza la observación del estado del formulario.
    } // Finaliza la configuración de la observación del ViewModel.

    private fun enfocaPrimerError(errors: UsuarisViewModel.ErrorsUsuari) { // Encuentra el primer campo inválido y mueve allí el foco.
        val primerError = when { // Selecciona el primer control que necesita atención.
            errors.nom != null -> tilNom.editText // Prioriza el nombre si el ViewModel indica que no es válido.
            errors.edat != null -> tilEdat.editText // Si el nombre es válido, selecciona la edad cuando tenga error.
            errors.estudis != null -> tilEstudis.editText // Si los anteriores son válidos, selecciona los estudios con error.
            errors.ambit != null -> chipsAmbit.getChildAt(0) // Si falla el ámbito, enfoca la primera opción del grupo.
            else -> null // Si no hay errores, no hay ningún control que enfocar.
        } // Finaliza la selección del control con el primer error.
        primerError?.requestFocus() // Solicita el foco de entrada al control seleccionado, si existe.
        primerError?.performAccessibilityAction( // Solicita también el foco de accesibilidad para TalkBack.
            AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, // Indica que se debe enfocar accesiblemente el control.
            null // Esta acción estándar no necesita argumentos.
        ) // Ejecuta la acción de accesibilidad cuando se encontró un control.
    } // Finaliza el enfoque accesible del primer error.

    private fun mostraErrors(errors: UsuarisViewModel.ErrorsUsuari) { // Refleja en los controles los errores de validación recibidos.
        tilNom.mostraError(errors.nom) // Muestra el error del nombre o lo limpia si no hay ninguno.
        tilEdat.mostraError(errors.edat) // Muestra el error de edad o lo limpia.
        tilEstudis.mostraError(errors.estudis) // Muestra el error de estudios o lo limpia.
        txtErrorAmbit.isVisible = errors.ambit != null // Enseña el mensaje del ámbito solo si ese campo tiene error.
        errors.ambit?.let { txtErrorAmbit.setText(it) } // Si hay recurso de error, lo asigna al texto visible.
    } // Finaliza la actualización de los errores en la interfaz.

    companion object { // Agrupa constantes y métodos de fábrica asociados al fragmento.
        private const val ARG_ID = "id_usuari" // Clave utilizada para pasar el ID del usuario que se editará.
        private const val SENSE_ID = -1 // Valor centinela que indica que no se ha proporcionado un ID.

        fun nou() = UsuariFragment() // Crea un formulario sin ID para registrar un usuario nuevo.

        fun editar(id: Int) = UsuariFragment().apply { // Crea un formulario para editar el usuario con el ID recibido.
            arguments = bundleOf(ARG_ID to id) // Guarda el ID dentro de los argumentos del nuevo fragmento.
        } // Finaliza la configuración del fragmento de edición.
    } // Finaliza el bloque de constantes y métodos de fábrica.
} // Finaliza la declaración de UsuariFragment.
