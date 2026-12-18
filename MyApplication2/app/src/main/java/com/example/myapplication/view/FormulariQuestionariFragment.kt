package com.example.myapplication // Indica el paquete principal al que pertenece esta pantalla.

import android.os.Bundle // Proporciona un contenedor para guardar y restaurar el estado de la pantalla.
import android.view.View // Permite acceder a las vistas y crear identificadores únicos.
import android.view.accessibility.AccessibilityNodeInfo // Define acciones de accesibilidad para TalkBack.
import android.widget.Button // Representa los botones para añadir preguntas y guardar.
import android.widget.LinearLayout // Contiene en vertical los campos de preguntas.
import android.widget.ScrollView // Permite desplazar el formulario hasta la última pregunta.
import android.widget.Toast // Muestra mensajes breves al usuario.
import androidx.core.os.bundleOf // Construye argumentos para crear el fragmento en modo edición.
import androidx.fragment.app.Fragment // Clase base de esta pantalla.
import androidx.fragment.app.activityViewModels // Obtiene el ViewModel compartido por los fragmentos de la actividad.
import com.example.myapplication.viewmodel.QuestionarisViewModel // Contiene las operaciones de lectura y escritura de cuestionarios.
import com.google.android.material.appbar.MaterialToolbar // Barra superior que muestra el título y el botón de regreso.
import com.google.android.material.chip.ChipGroup // Grupo de opciones para seleccionar el ámbito.
import com.google.android.material.textfield.TextInputLayout // Contenedor de entrada de texto con etiqueta y errores.

class FormulariQuestionariFragment : Fragment(R.layout.fragment_formulari_questionari) { // Declara el formulario y asocia su layout.

    private val viewModel: QuestionarisViewModel by activityViewModels() // Comparte el ViewModel durante toda la actividad.
    private val campsPreguntes = mutableListOf<TextInputLayout>() // Conserva los campos dinámicos de preguntas para leerlos y validarlos.
    private lateinit var tilTitol: TextInputLayout // Referencia al campo del título, inicializado al crear la vista.
    private lateinit var contenidorPreguntes: LinearLayout // Referencia al contenedor donde se añaden las preguntas.
    private lateinit var chipsAmbit: ChipGroup // Referencia al selector del ámbito del cuestionario.

    private val questionariId: Int? // Devuelve el identificador si el formulario está editando un cuestionario existente.
        get() = arguments?.getInt(ARG_ID, SENSE_ID)?.takeIf { it != SENSE_ID } // Lee el argumento y convierte el valor centinela en null.

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout del formulario ya está disponible.
        super.onViewCreated(view, savedInstanceState) // Ejecuta la inicialización estándar de Fragment.
        configurarFletxaEnrere(view) // Configura el botón de la barra superior para volver a la pantalla anterior.

        val toolbar = view.findViewById<MaterialToolbar>(R.id.barra) // Obtiene la barra superior del layout.
        val esEdicio = questionariId != null // Determina el modo según exista un identificador de cuestionario.
        toolbar.title = getString( // Asigna un título localizado que depende del modo del formulario.
            if (esEdicio) R.string.titol_editar_questionari else R.string.titol_crear_questionari // Elige el recurso para editar o crear.
        ) // Finaliza la asignación del título.

        tilTitol = view.findViewById(R.id.tilTitolQuestionari) // Enlaza el campo de texto del título.
        contenidorPreguntes = view.findViewById(R.id.contenidorPreguntes) // Enlaza el área donde se insertan campos de preguntas.
        chipsAmbit = view.findViewById(R.id.chipsAmbitQuestionari) // Enlaza el selector de ámbito.
        campsPreguntes.clear() // Evita conservar referencias a campos de una vista anterior.

        if (savedInstanceState != null) { // Comprueba si Android guardó el formulario, por ejemplo, antes de una rotación.
            restaurarState(savedInstanceState) // Restaura los valores que la persona estaba editando.
        } else if (esEdicio) { // Si no se restaura estado, comprueba si se está editando.
            val questionari = viewModel.obtenirPerId(questionariId!!) // Busca el cuestionario usando el ID recibido.
            if (questionari == null) { // Comprueba si el cuestionario ya no existe.
                Toast.makeText(requireContext(), R.string.questionari_no_disponible, Toast.LENGTH_SHORT) // Prepara un aviso de cuestionario no disponible.
                    .show() // Muestra el aviso.
                tornarEnrere() // Regresa porque no hay datos que se puedan editar.
                return // Detiene la configuración de una pantalla que ya se está cerrando.
            } // Termina la comprobación de existencia.
            tilTitol.editText?.setText(questionari.titol) // Carga el título actual en su campo.
            chipsAmbit.marcaAmbit(questionari.ambit) // Selecciona el ámbito que tiene guardado.
            questionari.contingutPreguntes.forEach(::afegirCampPregunta) // Crea un campo con el texto de cada pregunta guardada.
            if (questionari.contingutPreguntes.isEmpty()) afegirCampPregunta() // Añade un campo vacío si no hay preguntas detalladas.
        } else { // Si no hay estado guardado ni ID, se trata de un cuestionario nuevo.
            afegirCampPregunta() // Presenta inicialmente un campo para escribir la primera pregunta.
        } // Termina la carga inicial de datos.

        view.findViewById<Button>(R.id.btnAfegirPregunta).setOnClickListener { // Registra la acción del botón para añadir otra pregunta.
            afegirCampPregunta(enfocar = true) // Añade un campo nuevo y lleva el foco a él.
            val scroll = view.findViewById<ScrollView>(R.id.scrollQuestionari) // Obtiene el contenedor desplazable del formulario.
            scroll.post { scroll.smoothScrollTo(0, contenidorPreguntes.bottom) } // Desplaza suavemente hasta la zona inferior para mostrar la pregunta nueva.
        } // Termina la configuración del botón de añadir preguntas.
        view.findViewById<Button>(R.id.btnGuardar).apply { // Obtiene el botón principal y configura sus propiedades.
            setText(if (esEdicio) R.string.actualitzar else R.string.guardar) // Muestra «Actualizar» al editar o «Guardar» al crear.
            setOnClickListener { desarQuestionari() } // Valida y guarda cuando se pulsa el botón.
        } // Termina la configuración del botón de guardar.
    } // Finaliza la inicialización de la vista.

    private fun afegirCampPregunta(textInicial: String = "", enfocar: Boolean = false) { // Crea un campo de pregunta, opcionalmente con texto y foco iniciales.
        val numeroPregunta = campsPreguntes.size + 1 // Calcula el número secuencial para la etiqueta del nuevo campo.
        val camp = layoutInflater.inflate( // Infla el layout reutilizable de una pregunta.
            R.layout.item_pregunta_questionari, // Indica el recurso XML que define el campo.
            contenidorPreguntes, // Proporciona el contenedor padre para resolver correctamente los parámetros de diseño.
            false // Evita insertar la vista automáticamente antes de configurarla.
        ) as TextInputLayout // Convierte la vista inflada a su tipo concreto de campo con etiqueta.
        camp.id = View.generateViewId() // Asigna un ID único al contenedor del campo.
        camp.editText?.id = View.generateViewId() // Asigna otro ID único a la caja de texto interna si existe.
        camp.hint = getString(R.string.hint_pregunta_questionari, numeroPregunta) // Muestra «Pregunta N» como etiqueta localizada.
        camp.editText?.setText(textInicial) // Coloca el texto inicial si se está cargando una pregunta existente.
        contenidorPreguntes.addView(camp) // Inserta el campo en el layout visible.
        campsPreguntes.add(camp) // Conserva una referencia para validarlo y leer su contenido al guardar.

        if (enfocar) camp.editText?.let { // Si se solicitó foco y existe el campo interno, ejecuta las acciones siguientes.
            it.requestFocus() // Sitúa el foco de entrada de texto en la pregunta recién añadida.
            it.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null) // Mueve también el foco de accesibilidad de TalkBack al campo.
        } // Termina la gestión opcional del foco.
    } // Finaliza la creación del campo de pregunta.

    private fun desarQuestionari() { // Lee, valida y guarda el cuestionario actual.
        val titol = tilTitol.textEscrit().trim() // Obtiene el título y elimina espacios sobrantes al principio y al final.
        val ambit = chipsAmbit.ambitMarcat() // Obtiene el ámbito marcado o null si no se ha seleccionado uno.
        val preguntes = campsPreguntes.map { camp -> // Recorre los campos para crear la lista de preguntas introducidas.
            camp.textEscrit().trim().also { // Lee cada respuesta y la normaliza antes de devolverla.
                camp.error = if (it.isEmpty()) getString(R.string.error_obligatori) else null // Marca el campo vacío o elimina su error previo.
            } // Termina la actualización del error de este campo.
        } // Finaliza la obtención de las preguntas.
        tilTitol.error = if (titol.isEmpty()) getString(R.string.error_obligatori) else null // Marca el título como obligatorio si está vacío.
        view?.findViewById<View>(R.id.txtErrorAmbitQuestionari)?.visibility = // Busca el mensaje del ámbito y decide si debe mostrarse.
            if (ambit == null) View.VISIBLE else View.GONE // Enseña el error si no hay ámbito; en caso contrario, lo oculta.

        if (titol.isEmpty() || ambit == null || preguntes.any(String::isEmpty)) { // Comprueba todos los criterios obligatorios del formulario.
            val primerError = when { // Elige el primer campo inválido para ayudar a corregirlo.
                titol.isEmpty() -> tilTitol.editText // Prioriza el título si está vacío.
                ambit == null -> chipsAmbit.getChildAt(0) // Si falta el ámbito, enfoca la primera opción del grupo.
                else -> campsPreguntes[preguntes.indexOfFirst(String::isEmpty)].editText // En otro caso, selecciona la primera pregunta vacía.
            } // Termina la elección del primer error.
            primerError?.requestFocus() // Lleva el foco de entrada al control inválido si está disponible.
            primerError?.performAccessibilityAction( // Solicita que TalkBack enfoque accesiblemente el control inválido.
                AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, // Indica la acción estándar para mover el foco de accesibilidad.
                null // No hacen falta argumentos adicionales para esta acción.
            ) // Ejecuta la acción de accesibilidad.
            return // Impide guardar mientras existan datos obligatorios incorrectos.
        } // Finaliza la validación y el retorno temprano si hay errores.

        val alAcabar: (Boolean) -> Unit = { desat -> // Define cómo responder al resultado asíncrono del servidor.
            if (isAdded) { // Evita actualizar una pantalla que ya se ha separado de la actividad.
                if (!desat) { // Comprueba si el servidor rechazó la operación o se produjo un error.
                    Toast.makeText(requireContext(), R.string.questionari_no_disponible, Toast.LENGTH_SHORT).show() // Informa del fallo sin cerrar el formulario.
                } else { // Continúa cuando la API confirmó el alta o la modificación.
                    Toast.makeText( // Prepara el mensaje de confirmación de guardado.
                        requireContext(), // Usa el contexto de la pantalla actual para crear el Toast.
                        getString( // Obtiene el texto localizado apropiado para la operación realizada.
                            if (questionariId == null) R.string.toast_questionari_afegit else R.string.toast_modificat, // Elige el mensaje según el modo del formulario.
                            titol // Inserta el título en el mensaje localizado.
                        ), // Termina la obtención del mensaje localizado.
                        Toast.LENGTH_SHORT // Configura el aviso para que dure poco tiempo.
                    ).show() // Muestra el mensaje de confirmación.
                    tornarEnrere() // Vuelve a la pantalla anterior tras guardar correctamente.
                } // Finaliza el tratamiento del resultado.
            } // Finaliza el tratamiento del resultado.
        } // Finaliza la función de respuesta.
        if (questionariId == null) { // Distingue entre la creación y la edición.
            viewModel.afegir(titol, ambit, preguntes, alAcabar) // Envía el nuevo cuestionario a la API.
        } else { // En modo edición, conserva el ID original.
            viewModel.editar(questionariId!!, titol, ambit, preguntes, alAcabar) // Envía los cambios a la API.
        } // Finaliza la selección de la operación.
    } // Finaliza la validación y el guardado del cuestionario.

    private fun restaurarState(state: Bundle) { // Recupera los valores del formulario guardados ante una recreación.
        tilTitol.editText?.setText(state.getString(STATE_TITOL).orEmpty()) // Restaura el título o usa texto vacío si no estaba guardado.
        state.getInt(STATE_AMBIT, View.NO_ID).takeIf { it != View.NO_ID }?.let(chipsAmbit::check) // Restaura la opción de ámbito si había una seleccionada.
        val preguntes = state.getStringArrayList(STATE_PREGUNTES).orEmpty() // Recupera la lista de preguntas o una lista vacía.
        if (preguntes.isEmpty()) afegirCampPregunta() else preguntes.forEach(::afegirCampPregunta) // Restaura cada pregunta y garantiza un campo si no hay ninguna.
    } // Finaliza la restauración de los datos del formulario.

    override fun onSaveInstanceState(outState: Bundle) { // Se llama antes de destruir la vista para que Android pueda restaurarla.
        outState.putString(STATE_TITOL, tilTitol.textEscrit()) // Guarda el texto actual del título.
        outState.putInt(STATE_AMBIT, chipsAmbit.checkedChipId) // Guarda el ID del ámbito seleccionado.
        outState.putStringArrayList( // Guarda los textos de todas las preguntas en una lista serializable para Bundle.
            STATE_PREGUNTES, // Usa la clave definida para identificar las preguntas guardadas.
            ArrayList(campsPreguntes.map { it.textEscrit() }) // Convierte el contenido actual de los campos a ArrayList.
        ) // Finaliza el almacenamiento de preguntas.
        super.onSaveInstanceState(outState) // Deja que Fragment guarde también su estado propio.
    } // Finaliza el guardado del estado de la pantalla.

    companion object { // Agrupa constantes y métodos de fábrica asociados a la clase.
        private const val ARG_ID = "id_questionari" // Clave del argumento que identifica el cuestionario a editar.
        private const val SENSE_ID = -1 // Valor centinela que representa que no se ha proporcionado un ID.
        private const val STATE_TITOL = "estat_titol_questionari" // Clave para guardar y restaurar el título.
        private const val STATE_AMBIT = "estat_ambit_questionari" // Clave para guardar y restaurar el ámbito.
        private const val STATE_PREGUNTES = "estat_preguntes_questionari" // Clave para guardar y restaurar las preguntas.

        fun nou() = FormulariQuestionariFragment() // Crea un formulario sin ID, que funcionará en modo creación.

        fun editar(questionariId: Int) = FormulariQuestionariFragment().apply { // Crea un formulario para editar el cuestionario indicado.
            arguments = bundleOf(ARG_ID to questionariId) // Coloca el identificador en los argumentos del fragmento.
        } // Finaliza la creación del formulario de edición.
    } // Finaliza el bloque de constantes y métodos de fábrica.
} // Finaliza la declaración de FormulariQuestionariFragment.
