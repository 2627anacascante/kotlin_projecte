package com.example.myapplication.fragments

import android.os.Bundle // Proporciona el contenedor para leer argumentos y restaurar el estado del fragmento.
import android.view.View // Representa la vista raíz que se inicializa al crear la pantalla.
import android.widget.Button // Permite enlazar el botón para editar el cuestionario.
import android.widget.LinearLayout // Contiene en vertical la lista de preguntas del detalle.
import android.widget.TextView // Muestra el título, el resumen y cada pregunta.
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.os.bundleOf // Construye el Bundle de argumentos que identifica el cuestionario.
import androidx.fragment.app.Fragment // Clase base de esta pantalla implementada con fragmentos.
import com.example.myapplication.Questionari
import com.example.myapplication.R
import com.example.myapplication.model.EstatCarrega
import com.example.myapplication.viewmodel.QuestionarisViewModel // Proporciona acceso a los datos del cuestionario.
import com.google.android.material.appbar.MaterialToolbar // Permite actualizar el título de la barra superior.

class QuestionariFragment : Fragment(R.layout.fragment_questionari) { // Declara la pantalla de detalle y asocia su layout XML.

    private val viewModel: QuestionarisViewModel by appViewModels()
    private var questionariId: Int = SENSE_ID // Guarda el ID del cuestionario; empieza con un valor que indica que falta.
    private lateinit var titol: TextView // Referencia al texto que presenta el título del cuestionario.
    private lateinit var resum: TextView // Referencia al texto con número de preguntas y ámbito.
    private lateinit var preguntes: LinearLayout // Referencia al contenedor donde se dibujan las preguntas.
    private lateinit var btnEditar: Button // Referencia al botón para abrir el formulario de edición.
    private lateinit var txtEstatCarrega: TextView
    private var errorDeDisponibilitatMostrat = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout ya está creado.
        super.onViewCreated(view, savedInstanceState) // Ejecuta la inicialización normal de Fragment.
        questionariId = arguments?.getInt(ARG_ID, SENSE_ID) ?: SENSE_ID // Lee el ID recibido o usa el valor centinela si no hay argumento.

        view.findViewById<MaterialToolbar>(R.id.barra).setNavigationOnClickListener { // Configura la flecha de la barra para volver a la pantalla previa.
            parentFragmentManager.popBackStack()
        }
        titol = view.findViewById(R.id.txtTitolDetallQuestionari) // Enlaza la vista que mostrará el título.
        resum = view.findViewById(R.id.txtResumDetallQuestionari) // Enlaza la vista que mostrará el resumen.
        preguntes = view.findViewById(R.id.llistaPreguntesDetall) // Enlaza el contenedor de las preguntas.
        btnEditar = view.findViewById(R.id.btnEditarQuestionari) // Enlaza el botón que permite editar este cuestionario.
        btnEditar.setOnClickListener { // Registra la acción que se ejecuta al pulsar Editar.
            parentFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, FormulariQuestionariFragment.editar(questionariId))
                .addToBackStack(null)
                .commit()
        } // Termina la configuración del botón de edición.
        txtEstatCarrega = view.findViewById(R.id.txtEstatCarregaDetall)
        viewModel.questionaris.observe(viewLifecycleOwner) { renderitza() }
        viewModel.estatCarrega.observe(viewLifecycleOwner) { renderitza() }
        renderitza() // Carga y presenta los datos del cuestionario en las vistas.
    } // Finaliza la inicialización de la pantalla.

    private fun renderitza() { // Busca los datos actuales y actualiza el contenido visual del detalle.
        when (viewModel.estatCarrega.value) {
            EstatCarrega.CARREGANT, null -> {
                mostrarEstat(getString(R.string.carregant_llista))
                return
            }
            EstatCarrega.ERROR -> {
                mostrarEstat(viewModel.error.value ?: getString(R.string.error_carrega_llista))
                return
            }
            EstatCarrega.CARREGAT -> Unit
        }
        val questionari = viewModel.obtenirPerId(questionariId) // Recupera del ViewModel el cuestionario identificado por el ID.
        if (questionari == null) { // Comprueba si ya no existe el cuestionario solicitado.
            mostrarEstat(getString(R.string.questionari_no_disponible))
            btnEditar.isVisible = false
            if (!errorDeDisponibilitatMostrat) {
                errorDeDisponibilitatMostrat = true
                Toast.makeText(requireContext(), R.string.questionari_no_disponible, Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
            return // Detiene el renderizado para no acceder a datos inexistentes.
        } // Finaliza la comprobación de existencia.

        errorDeDisponibilitatMostrat = false
        txtEstatCarrega.isVisible = false
        view?.findViewById<View>(R.id.contenidorDetallQuestionari)?.isVisible = true
        btnEditar.isVisible = true
        view?.findViewById<MaterialToolbar>(R.id.barra)?.title = questionari.titol // Actualiza el título de la barra si la vista y la barra están disponibles.
        titol.text = questionari.titol // Muestra el título dentro del contenido de la pantalla.
        resum.text = getString( // Crea el resumen usando el formato localizado definido en recursos.
            R.string.detall_questionari, // Indica el recurso de texto con marcadores para cantidad y ámbito.
            questionari.preguntes, // Proporciona el número de preguntas para el primer marcador.
            questionari.ambit.nom // Proporciona el nombre del ámbito para el segundo marcador.
        ) // Finaliza el formato y asignación del resumen.
        preguntes.removeAllViews() // Elimina preguntas anteriores para evitar duplicados al volver a renderizar.
        if (questionari.contingutPreguntes.isEmpty()) { // Comprueba si hay texto detallado de preguntas guardado.
            preguntes.addView(TextView(requireContext()).apply { // Crea un texto para informar de que no hay preguntas detalladas.
                setText(R.string.questionari_sense_preguntes) // Carga el mensaje localizado para este caso.
                setTextColor(resources.getColor(R.color.text_principal, requireContext().theme)) // Aplica el color principal respetando el tema actual.
                textSize = 16f // Establece un tamaño legible para el mensaje.
            }) // Añade el mensaje al contenedor de preguntas.
        } else { // Si existen preguntas detalladas, las presenta una por una.
            questionari.contingutPreguntes.forEachIndexed { index, pregunta -> // Recorre las preguntas conservando su posición.
                preguntes.addView(TextView(requireContext()).apply { // Crea un TextView para representar una pregunta.
                    text = getString(R.string.pregunta_detall, index + 1, pregunta) // Numera la pregunta y la formatea con el texto localizado.
                    setTextColor(resources.getColor(R.color.text_principal, requireContext().theme)) // Aplica el color principal del tema.
                    textSize = 16f // Usa un tamaño de texto legible.
                    setPadding(0, 12, 0, 12) // Añade separación vertical alrededor del texto.
                }) // Inserta la pregunta en el contenedor.
            } // Finaliza el recorrido de preguntas.
        } // Finaliza la selección entre mensaje vacío y lista de preguntas.
    } // Finaliza la actualización de la interfaz del detalle.

    private fun mostrarEstat(missatge: String) {
        txtEstatCarrega.text = missatge
        txtEstatCarrega.isVisible = true
        view?.findViewById<View>(R.id.contenidorDetallQuestionari)?.isVisible = false
        btnEditar.isVisible = false
    }

    companion object { // Agrupa constantes y métodos de fábrica relacionados con este fragmento.
        private const val ARG_ID = "id_questionari" // Nombre de la clave usada para pasar el ID en los argumentos.
        private const val SENSE_ID = -1 // Valor centinela usado cuando no se ha proporcionado un identificador.

        fun detall(questionariId: Int) = QuestionariFragment().apply { // Crea un fragmento de detalle para el ID indicado.
            arguments = bundleOf(ARG_ID to questionariId) // Guarda el ID en sus argumentos para recuperarlo al inicializarse.
        } // Termina la creación del fragmento configurado.
    } // Finaliza el bloque de constantes y métodos de fábrica.
} // Finaliza la declaración de QuestionariFragment.
