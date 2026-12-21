package com.example.myapplication // Sitúa esta pantalla en el paquete principal de la aplicación.

import android.os.Bundle // Permite recibir el estado guardado del fragmento al recrear la pantalla.
import android.util.Log // Permite registrar mensajes de diagnóstico en Logcat.
import android.view.View // Representa la vista raíz que contiene los componentes de esta pantalla.
import android.widget.TextView
import android.widget.Toast // Permite mostrar mensajes breves de confirmación.
import androidx.fragment.app.Fragment // Proporciona la clase base para implementar una pantalla con fragmentos.
import androidx.fragment.app.activityViewModels // Permite compartir el ViewModel con otros fragmentos de la actividad.
import androidx.recyclerview.widget.LinearLayoutManager // Organiza los elementos de la lista verticalmente.
import com.google.android.material.chip.ChipGroup // Permite acceder a los chips para filtrar por ámbito.
import androidx.recyclerview.widget.RecyclerView // Muestra la lista desplazable de cuestionarios.
import com.google.android.material.appbar.MaterialToolbar // Representa la barra superior con acciones.
import com.google.android.material.dialog.MaterialAlertDialogBuilder // Construye el diálogo de confirmación al borrar.
import com.example.myapplication.viewmodel.QuestionarisViewModel // Contiene los datos y operaciones de cuestionarios.

class QuestionarisFragment : Fragment(R.layout.fragment_questionaris) { // Declara la pantalla de lista y asocia su layout XML.

    private val viewModel: QuestionarisViewModel by activityViewModels() // Obtiene el ViewModel compartido durante la vida de la actividad.
    private lateinit var adapter: QuestionarisAdapter // Guarda el adaptador que conecta la lista de datos con RecyclerView.

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout de la pantalla ya está creado.
        super.onViewCreated(view, savedInstanceState) // Ejecuta la inicialización estándar de Fragment.

        // El adaptador recibe los datos y las funciones que ejecutará cuando se interactúe con cada fila.
        adapter = QuestionarisAdapter( // Crea el adaptador de la lista de cuestionarios.
            viewModel.questionaris.value.orEmpty(), // Pasa al adaptador la lista de cuestionarios disponible en el ViewModel.
            ::veureQuestionari, // Pasa la función que abre el detalle al tocar una fila.
            ::esborrarQuestionari // Pasa la función que inicia el flujo para borrar una fila.
        ) // Finaliza la construcción del adaptador.
        val llista = view.findViewById<RecyclerView>(R.id.llista) // Busca la lista RecyclerView declarada en el layout.
        val txtBuida = view.findViewById<TextView>(R.id.txtLlistaBuida)
        val txtEstatCarrega = view.findViewById<TextView>(R.id.txtEstatCarrega)
        llista.layoutManager = LinearLayoutManager(requireContext()) // Configura las filas en una columna vertical.
        llista.adapter = adapter // Asocia el adaptador para que RecyclerView pueda mostrar cuestionarios.

        val chipsFiltre = view.findViewById<ChipGroup>(R.id.chipsFiltreQuestionaris) // Obtiene el grupo de filtros por ámbito.
        chipsFiltre.check(idChipAmbit(viewModel.ambitFiltrat.value)) // Marca el chip correspondiente al filtro que ya guarda el ViewModel.
        chipsFiltre.setOnCheckedStateChangeListener { group, _ -> // Escucha cuándo cambia la opción seleccionada en el grupo.
            viewModel.filtrarPerAmbit(group.ambitMarcat()) // Envía el ámbito seleccionado al ViewModel para actualizar la lista.
        } // Finaliza la configuración del listener del filtro.
        viewModel.questionaris.observe(viewLifecycleOwner) { questionaris ->
            adapter.update(questionaris)
            txtBuida.visibility = if (
                viewModel.estatCarrega.value == QuestionarisViewModel.EstatCarrega.CARREGAT && questionaris.isEmpty()
            ) View.VISIBLE else View.GONE
        }
        viewModel.estatCarrega.observe(viewLifecycleOwner) { estat ->
            when (estat) {
                QuestionarisViewModel.EstatCarrega.CARREGANT -> {
                    txtBuida.visibility = View.GONE
                    txtEstatCarrega.text = getString(R.string.carregant_llista)
                    txtEstatCarrega.visibility = View.VISIBLE
                }
                QuestionarisViewModel.EstatCarrega.CARREGAT -> {
                    txtEstatCarrega.visibility = View.GONE
                    txtBuida.visibility = if (viewModel.questionaris.value.isNullOrEmpty()) View.VISIBLE else View.GONE
                }
                QuestionarisViewModel.EstatCarrega.ERROR -> {
                    txtBuida.visibility = View.GONE
                    txtEstatCarrega.text = viewModel.error.value ?: getString(R.string.error_carrega_llista)
                    txtEstatCarrega.visibility = View.VISIBLE
                }
            }
        }
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null && viewModel.estatCarrega.value != QuestionarisViewModel.EstatCarrega.CARREGANT) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
            if (viewModel.estatCarrega.value == QuestionarisViewModel.EstatCarrega.ERROR) {
                txtEstatCarrega.text = error ?: getString(R.string.error_carrega_llista)
            }
        }

        // La barra superior permite crear un cuestionario nuevo o abrir el menú general de la aplicación.
        val barra = view.findViewById<MaterialToolbar>(R.id.barra) // Obtiene la barra que contiene las acciones.
        barra.setOnMenuItemClickListener { item -> // Escucha la selección de una acción de la barra.
            when (item.itemId) { // Comprueba qué elemento del menú se ha pulsado.
                R.id.accio_afegir -> navegarA(FormulariQuestionariFragment.nou()) // Abre el formulario compartido en modo creación.
                R.id.accio_menu -> mostrarMenuPrincipal(barra) // Abre el menú principal anclado a la barra.
            } // Finaliza la selección de la acción correspondiente.
            true // Indica que el evento del elemento de menú se ha gestionado.
        } // Finaliza la configuración del listener del menú.

        configurarBarraInferior(view, R.id.nav_questionaris) // Configura la navegación inferior y selecciona la sección de cuestionarios.
    } // Finaliza la inicialización de la pantalla.

    private fun veureQuestionari(questionari: Questionari) { // Abre el detalle del cuestionario seleccionado.
        navegarA(QuestionariFragment.detall(questionari.id)) // Crea el fragmento de detalle con el ID y navega hacia él.
    } // Finaliza la navegación al detalle.

    private fun esborrarQuestionari(questionari: Questionari) { // Pide confirmación antes de borrar un cuestionario.
        MaterialAlertDialogBuilder(requireContext()) // Crea un diálogo Material usando el contexto actual.
            .setTitle(R.string.dialeg_titol_questionari) // Establece el título localizado del diálogo.
            .setMessage(R.string.dialeg_missatge) // Explica en el mensaje que la operación no se puede deshacer.
            .setNegativeButton(R.string.cancellar, null) // Añade la opción de cancelar sin ejecutar ninguna operación.
            .setPositiveButton(R.string.esborrar) { _, _ -> // Registra lo que sucede al confirmar el borrado.
                viewModel.eliminar(questionari) { eliminat -> // Solicita el borrado remoto y recibe su resultado.
                    if (isAdded && eliminat) avisa(R.string.toast_eliminat, questionari.titol) // Avisa solo si el servidor confirmó el borrado.
                } // Finaliza la respuesta al borrado.
            } // Finaliza la acción de confirmación.
            .show() // Presenta el diálogo en pantalla.
    } // Finaliza el flujo de confirmación para borrar.

    private fun idChipAmbit(ambit: Ambit?): Int = when (ambit) { // Convierte el ámbito guardado en el ID del chip correspondiente.
        Ambit.INFORMATICA -> R.id.chipInformatica // Devuelve el chip de Informática.
        Ambit.SANITAT -> R.id.chipSanitat // Devuelve el chip de Sanidad.
        Ambit.EDUCACIO -> R.id.chipEducacio // Devuelve el chip de Educación.
        Ambit.ART -> R.id.chipArt // Devuelve el chip de Arte.
        Ambit.ENGINYERIA -> R.id.chipEnginyeria // Devuelve el chip de Ingeniería.
        null -> R.id.chipTotsQuestionaris // Si no hay filtro, selecciona el chip que representa todos los ámbitos.
    } // Finaliza la conversión del ámbito a un ID de vista.

    /** Muestra un Toast y registra el mismo texto en Logcat, donde se puede filtrar por "Questionaris". */
    private fun avisa(missatge: Int, nom: String) { // Construye y presenta un aviso asociado a un recurso de texto y un nombre.
        val text = getString(missatge, nom) // Obtiene la cadena localizada e inserta el nombre del cuestionario.
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show() // Muestra el aviso durante un periodo breve.
        Log.d("Questionaris", text) // Escribe el mismo mensaje en Logcat con la etiqueta Questionaris.
    } // Finaliza la presentación y registro del aviso.
} // Finaliza la declaración de QuestionarisFragment.
