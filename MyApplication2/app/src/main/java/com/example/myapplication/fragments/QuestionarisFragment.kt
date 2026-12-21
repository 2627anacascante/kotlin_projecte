package com.example.myapplication.fragments

import android.os.Bundle // Permite recibir el estado guardado del fragmento al recrear la pantalla.
import android.view.View // Representa la vista raíz que contiene los componentes de esta pantalla.
import android.widget.TextView
import android.widget.Toast // Permite mostrar mensajes breves de confirmación.
import androidx.appcompat.widget.PopupMenu
import androidx.fragment.app.Fragment // Proporciona la clase base para implementar una pantalla con fragmentos.
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager // Organiza los elementos de la lista verticalmente.
import com.google.android.material.chip.ChipGroup // Permite acceder a los chips para filtrar por ámbito.
import androidx.recyclerview.widget.RecyclerView // Muestra la lista desplazable de cuestionarios.
import com.example.myapplication.Ambit
import com.example.myapplication.Questionari
import com.example.myapplication.R
import com.example.myapplication.adapters.QuestionarisAdapter
import com.example.myapplication.model.EstatCarrega
import com.google.android.material.appbar.MaterialToolbar // Representa la barra superior con acciones.
import com.google.android.material.bottomnavigation.BottomNavigationView // Permite marcar y navegar entre las secciones principales.
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.myapplication.viewmodel.QuestionarisViewModel // Contiene los datos y operaciones de cuestionarios.

class QuestionarisFragment : Fragment(R.layout.fragment_questionaris) { // Declara la pantalla de lista y asocia su layout XML.

    private val viewModel: QuestionarisViewModel by appViewModels()
    private lateinit var adapter: QuestionarisAdapter // Guarda el adaptador que conecta la lista de datos con RecyclerView.

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout de la pantalla ya está creado.
        super.onViewCreated(view, savedInstanceState) // Ejecuta la inicialización estándar de Fragment.

        // El adaptador recibe los datos y las funciones que ejecutará cuando se interactúe con cada fila.
        adapter = QuestionarisAdapter( // Crea el adaptador de la lista de cuestionarios.
            viewModel.questionaris.value.orEmpty(), // Pasa al adaptador la lista de cuestionarios disponible en el ViewModel.
            { questionari -> navegarA(QuestionariFragment.detall(questionari.id)) },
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
            viewModel.filtrarPerAmbit(group.ambitMarcat())
        } // Finaliza la configuración del listener del filtro.
        viewModel.questionaris.observe(viewLifecycleOwner) { questionaris ->
            adapter.update(questionaris)
            txtBuida.visibility = if (
                viewModel.estatCarrega.value == EstatCarrega.CARREGAT && questionaris.isEmpty()
            ) View.VISIBLE else View.GONE
        }
        viewModel.estatCarrega.observe(viewLifecycleOwner) { estat ->
            when (estat) {
                EstatCarrega.CARREGANT -> {
                    txtBuida.visibility = View.GONE
                    txtEstatCarrega.text = getString(R.string.carregant_llista)
                    txtEstatCarrega.visibility = View.VISIBLE
                }
                EstatCarrega.CARREGAT -> {
                    txtEstatCarrega.visibility = View.GONE
                    txtBuida.visibility = if (viewModel.questionaris.value.isNullOrEmpty()) View.VISIBLE else View.GONE
                }
                EstatCarrega.ERROR -> {
                    txtBuida.visibility = View.GONE
                    txtEstatCarrega.text = viewModel.error.value ?: getString(R.string.error_carrega_llista)
                    txtEstatCarrega.visibility = View.VISIBLE
                }
            }
        }
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null && viewModel.estatCarrega.value != EstatCarrega.CARREGANT) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show()
            }
            if (viewModel.estatCarrega.value == EstatCarrega.ERROR) {
                txtEstatCarrega.text = error ?: getString(R.string.error_carrega_llista)
            }
        }

        // La barra superior permite crear un cuestionario nuevo o abrir el menú general de la aplicación.
        val barra = view.findViewById<MaterialToolbar>(R.id.barra) // Obtiene la barra que contiene las acciones.
        barra.setOnMenuItemClickListener { item -> // Escucha la selección de una acción de la barra.
            when (item.itemId) { // Comprueba qué elemento del menú se ha pulsado.
                R.id.accio_afegir -> navegarA(FormulariQuestionariFragment.nou())
                R.id.accio_menu -> mostrarMenuPrincipal(barra)
            } // Finaliza la selección de la acción correspondiente.
            true // Indica que el evento del elemento de menú se ha gestionado.
        } // Finaliza la configuración del listener del menú.

        // Configura la navegación inferior y selecciona la sección de cuestionarios.
        view.findViewById<BottomNavigationView>(R.id.navInferior).apply {
            selectedItemId = R.id.nav_questionaris
            setOnItemSelectedListener { item ->
                if (item.itemId != R.id.nav_questionaris) {
                    when (item.itemId) {
                        R.id.nav_usuaris -> navegarAPrincipal(UsuarisFragment())
                        R.id.nav_filtre -> navegarAPrincipal(FiltreFragment())
                    }
                }
                true
            }
        }
    } // Finaliza la inicialización de la pantalla.

    // Substitueix el fragment actual pel nou i el guarda a la pila (backstack).
    private fun navegarA(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainerView, fragment)
            .addToBackStack(null)
            .commit()
    }

    /** Destí de primer nivell: buida la pila i carrega el fragment (sense tornar enrere). */
    private fun navegarAPrincipal(fragment: Fragment) {
        parentFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        parentFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainerView, fragment)
            .commit()
    }

    // Menú real de l'app (PopupMenu ancorat a la icona ⋮ de la barra).
    private fun mostrarMenuPrincipal(ancora: View) {
        val popup = PopupMenu(requireContext(), ancora)
        popup.menuInflater.inflate(R.menu.menu_principal, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.accio_configuracio -> navegarA(ConfiguracioFragment())
                R.id.accio_dades -> navegarA(DadesPersonalsFragment())
                R.id.accio_ajuda -> navegarA(AjudaFragment())
                R.id.accio_tancar_sessio -> navegarAPrincipal(LoginFragment())
            }
            true
        }
        popup.show()
    }

    private fun esborrarQuestionari(questionari: Questionari) { // Pide confirmación antes de borrar un cuestionario.
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialeg_titol_questionari) // Establece el título localizado del diálogo.
            .setMessage(R.string.dialeg_missatge) // Explica en el mensaje que la operación no se puede deshacer.
            .setNegativeButton(R.string.cancellar, null) // Añade la opción de cancelar sin ejecutar ninguna operación.
            .setPositiveButton(R.string.esborrar) { _, _ -> // Registra lo que sucede al confirmar el borrado.
                viewModel.eliminar(questionari) { deleted ->
                    if (isAdded && deleted) {
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.toast_eliminat, questionari.titol),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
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

} // Finaliza la declaración de QuestionarisFragment.
