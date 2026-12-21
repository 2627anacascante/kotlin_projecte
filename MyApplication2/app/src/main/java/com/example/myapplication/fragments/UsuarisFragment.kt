package com.example.myapplication.fragments

import android.os.Bundle // Permite recibir el estado guardado si Android recrea el fragmento.
import android.util.Log // Permite registrar avisos de operaciones en Logcat.
import android.view.View // Representa las vistas del layout y el contenedor de la pantalla.
import android.widget.Button // Permite acceder al botón que quita el filtro activo.
import android.widget.TextView // Permite mostrar el resumen y el mensaje de lista vacía.
import android.widget.Toast // Permite mostrar confirmaciones breves al usuario.
import androidx.appcompat.widget.PopupMenu
import androidx.appcompat.widget.SearchView // Proporciona el campo de búsqueda integrado en la barra superior.
import androidx.core.view.isVisible // Permite cambiar fácilmente la visibilidad de una vista.
import androidx.fragment.app.Fragment // Proporciona la clase base para implementar esta pantalla.
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.ItemTouchHelper // Añade gestos de deslizamiento a las filas de RecyclerView.
import androidx.recyclerview.widget.LinearLayoutManager // Organiza verticalmente los elementos de la lista.
import androidx.recyclerview.widget.RecyclerView // Muestra la lista desplazable de usuarios.
import com.example.myapplication.FiltreUsuaris
import com.example.myapplication.R
import com.example.myapplication.Usuari
import com.example.myapplication.adapters.UsuarisAdapter
import com.example.myapplication.UsuarisViewModel
import com.example.myapplication.model.AccioUsuari
import com.example.myapplication.model.EstatCarrega
import com.example.myapplication.viewmodel.FiltreViewModel // Gestiona y conserva los criterios de búsqueda y filtro.
import com.google.android.material.appbar.MaterialToolbar // Representa la barra superior con búsqueda y acciones.
import com.google.android.material.bottomnavigation.BottomNavigationView // Permite marcar y navegar entre las secciones principales.
import com.google.android.material.dialog.MaterialAlertDialogBuilder // Construye el diálogo Material para confirmar un borrado.

class UsuarisFragment : Fragment(R.layout.fragment_usuaris) { // Declara la pantalla de usuarios y asocia su layout XML.

    private val viewModel: UsuarisViewModel by appViewModels()
    private val filtreViewModel: FiltreViewModel by appViewModels()

    private lateinit var adapter: UsuarisAdapter // Guarda el adaptador que conecta los datos con las filas visuales.
    private lateinit var llista: RecyclerView // Guarda la lista desplazable de usuarios.
    private lateinit var barra: MaterialToolbar // Guarda la barra superior con acciones y búsqueda.
    private lateinit var franjaFiltre: View // Guarda la franja que aparece cuando hay un filtro activo.
    private lateinit var txtResum: TextView // Guarda el texto que resume los resultados visibles y totales.
    private lateinit var txtBuida: TextView // Guarda el mensaje que informa de que no hay usuarios visibles.
    private lateinit var txtEstatCarrega: TextView
    private lateinit var btnTreureFiltre: Button // Guarda el botón que limpia el filtro.

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout ya está creado.
        super.onViewCreated(view, savedInstanceState) // Ejecuta la inicialización estándar de Fragment.
        initComponents(view) // Busca las vistas del layout y las asigna a las propiedades.
        setupRecyclerView() // Configura el adaptador, el diseño vertical y el gesto de deslizamiento.
        setupListeners() // Conecta los botones, el campo de búsqueda y las acciones de la barra.
        observeViewModel() // Observa los datos y eventos que publican los ViewModels.

        // Configura la navegación inferior y selecciona la sección de usuarios.
        view.findViewById<BottomNavigationView>(R.id.navInferior).apply {
            selectedItemId = R.id.nav_usuaris
            setOnItemSelectedListener { item ->
                if (item.itemId != R.id.nav_usuaris) {
                    when (item.itemId) {
                        R.id.nav_questionaris -> navegarAPrincipal(QuestionarisFragment())
                        R.id.nav_filtre -> navegarAPrincipal(FiltreFragment())
                    }
                }
                true
            }
        }
    } // Finaliza la inicialización de la vista.

    private fun initComponents(view: View) { // Busca los controles del layout y los guarda en sus propiedades.
        llista = view.findViewById(R.id.llista) // Obtiene el RecyclerView que mostrará los usuarios.
        barra = view.findViewById(R.id.barra) // Obtiene la barra superior.
        franjaFiltre = view.findViewById(R.id.franjaFiltre) // Obtiene la franja que indica si el filtro está activo.
        txtResum = view.findViewById(R.id.txtResumFiltre) // Obtiene el texto con el resumen de resultados.
        txtBuida = view.findViewById(R.id.txtLlistaBuida) // Obtiene el mensaje que se muestra cuando la lista está vacía.
        txtEstatCarrega = view.findViewById(R.id.txtEstatCarrega)
        btnTreureFiltre = view.findViewById(R.id.btnTreureFiltre) // Obtiene el botón para restablecer los filtros.
    } // Finaliza la búsqueda y asignación de los controles.

    private fun setupRecyclerView() { // Configura la lista, sus filas y el gesto de deslizamiento.
        adapter = UsuarisAdapter( // Crea el adaptador inicializado con una lista vacía.
            emptyList(), // No muestra elementos hasta que el ViewModel publique los datos.
            alModificar = { usuari -> navegarA(UsuariFragment.editar(usuari.id)) },
            alEsborrar = { usuari -> confirmarEsborrar(usuari) } // Al pulsar borrar en la fila, pide confirmación para eliminarla.
        ) // Finaliza la creación del adaptador.
        llista.layoutManager = LinearLayoutManager(requireContext()) // Muestra las filas en una columna vertical.
        llista.adapter = adapter // Asocia el adaptador a RecyclerView.

        // El gesto de deslizar una fila hacia cualquiera de los lados ofrece otra forma de pedir su borrado.
        val swipeCallback = object : ItemTouchHelper.SimpleCallback( // Crea un manejador de gestos de movimiento sobre filas.
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT // Desactiva arrastrar filas y permite deslizar a izquierda o derecha.
        ) { // Comienza la implementación del manejador de gestos.
            override fun onMove( // Implementa el movimiento de una fila sobre otra.
                recyclerView: RecyclerView, // Recibe la lista donde sucede el movimiento.
                viewHolder: RecyclerView.ViewHolder, // Recibe la fila que se está moviendo.
                target: RecyclerView.ViewHolder // Recibe la fila destino del movimiento.
            ): Boolean = false // No permite reordenar usuarios arrastrando filas.

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) { // Se ejecuta cuando se completa un deslizamiento.
                val posicio = viewHolder.bindingAdapterPosition // Obtiene la posición actual de la fila en el adaptador.
                if (posicio == RecyclerView.NO_POSITION) return // Ignora el gesto si la fila ya no ocupa una posición válida.
                confirmarEsborrar(adapter.usuariA(posicio), posicio) // Pide confirmación para ese usuario y guarda la posición para restaurar la fila si se cancela.
            } // Finaliza el tratamiento del deslizamiento.
        } // Finaliza la definición de los gestos para las filas.
        ItemTouchHelper(swipeCallback).attachToRecyclerView(llista) // Conecta el manejador de deslizamiento a la lista.
    } // Finaliza la configuración de RecyclerView.

    private fun setupListeners() { // Registra las acciones de botones, búsqueda y barra superior.
        btnTreureFiltre.setOnClickListener { filtreViewModel.netejarFiltre() }

        val cerca = barra.menu.findItem(R.id.accio_cerca).actionView as SearchView // Obtiene el SearchView definido como acción en el menú.
        cerca.queryHint = getString(R.string.hint_cerca) // Muestra una sugerencia localizada sobre qué se puede buscar.
        val textActual = filtreViewModel.filtre.value?.text.orEmpty() // Recupera el texto de búsqueda actual o usa una cadena vacía.
        if (textActual.isNotEmpty()) { // Comprueba si ya hay una búsqueda guardada.
            barra.menu.findItem(R.id.accio_cerca).expandActionView() // Expande el campo para que la búsqueda actual sea visible.
            cerca.setQuery(textActual, false) // Rellena el campo sin enviar una nueva búsqueda como acción del usuario.
        } // Finaliza la restauración opcional del texto de búsqueda.
        // Se usa un objeto porque SearchView.OnQueryTextListener requiere implementar dos métodos.
        cerca.setOnQueryTextListener(object : SearchView.OnQueryTextListener { // Registra las reacciones a enviar o cambiar el texto buscado.
            override fun onQueryTextSubmit(query: String?): Boolean { // Se ejecuta cuando la persona confirma una búsqueda.
                cerca.clearFocus() // Oculta el teclado quitando el foco del campo.
                return true // Indica que el envío de la búsqueda se ha gestionado.
            } // Finaliza la acción de envío.

            override fun onQueryTextChange(newText: String?): Boolean { // Se ejecuta cada vez que cambia el contenido del campo.
                filtreViewModel.canviaText(newText.orEmpty())
                return true // Indica que el cambio se ha gestionado.
            } // Finaliza la acción de cambio del texto.
        }) // Finaliza el registro del listener de búsqueda.

        barra.setOnMenuItemClickListener { item -> // Escucha las acciones seleccionadas en la barra superior.
            when (item.itemId) { // Decide qué acción corresponde al elemento pulsado.
                R.id.accio_afegir -> navegarA(UsuariFragment.nou())
                R.id.accio_menu -> mostrarMenuPrincipal(barra)
            } // Finaliza la selección de la acción de menú.
            true // Indica que el evento del elemento de menú se ha procesado.
        } // Finaliza el listener de la barra superior.
    } // Finaliza la configuración de los listeners.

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

    private fun observeViewModel() { // Conecta los cambios publicados por los ViewModels con la interfaz.
        viewModel.usuaris.observe(viewLifecycleOwner) { it -> // Observa la lista visible mientras esta vista esté activa.
            adapter.updateList(it) // Sustituye los datos del adaptador por la lista actual.
            txtBuida.isVisible = viewModel.estatCarrega.value == EstatCarrega.CARREGAT && it.isEmpty()
            txtBuida.setText(if (viewModel.total.value == 0) R.string.usuaris_buits else R.string.llista_buida)
            txtResum.text = getString(R.string.resum_filtre, it.size, viewModel.total.value ?: 0) // Muestra cuántos usuarios pasan el filtro y cuántos hay en total.
        } // Finaliza la observación de la lista de usuarios.
        viewModel.estatCarrega.observe(viewLifecycleOwner) { estat ->
            when (estat) {
                EstatCarrega.CARREGANT -> {
                    txtBuida.isVisible = false
                    txtEstatCarrega.text = getString(R.string.carregant_llista)
                    txtEstatCarrega.isVisible = true
                }
                EstatCarrega.CARREGAT -> {
                    txtEstatCarrega.isVisible = false
                    txtBuida.isVisible = viewModel.usuaris.value.isNullOrEmpty()
                }
                EstatCarrega.ERROR -> {
                    txtBuida.isVisible = false
                    txtEstatCarrega.text = viewModel.error.value ?: getString(R.string.error_carrega_llista)
                    txtEstatCarrega.isVisible = true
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
        filtreViewModel.filtre.observe(viewLifecycleOwner) { filtre -> // Observa los cambios de criterios del filtro.
            franjaFiltre.isVisible = filtre.esActiu // Muestra u oculta la franja según el filtro tenga algún criterio activo.
            viewModel.actualitzaLlista(filtre) // Vuelve a calcular la lista visible según el filtro actual.
        } // Finaliza la observación del filtro.
        viewModel.accioEvent.observe(viewLifecycleOwner) { accio -> // Observa eventos puntuales de alta, edición o eliminación.
            val missatge = when (accio) { // Convierte el evento recibido en el recurso de mensaje correspondiente.
                AccioUsuari.AFEGIT -> R.string.toast_usuari_afegit // Selecciona el mensaje para un usuario añadido.
                AccioUsuari.MODIFICAT -> R.string.toast_usuari_modificat // Selecciona el mensaje para un usuario modificado.
                AccioUsuari.ELIMINAT -> R.string.toast_usuari_eliminat // Selecciona el mensaje para un usuario eliminado.
                AccioUsuari.NONE -> null // No crea un mensaje cuando no hay ningún evento pendiente.
            } // Finaliza la conversión del evento a mensaje.
            if (missatge != null) { // Solo presenta y consume eventos que tienen un mensaje asociado.
                avisa(getString(missatge)) // Muestra y registra el texto localizado.
                viewModel.resetEvent() // Limpia el evento para evitar volver a mostrar el mismo aviso.
            } // Finaliza el tratamiento del evento consumible.
        } // Finaliza la observación de eventos de usuario.
    } // Finaliza la conexión de observadores.

    /** La posición solo se proporciona al borrar con swipe; si se cancela, la fila vuelve a su estado normal. */
    private fun confirmarEsborrar(usuari: Usuari, posicioSwipe: Int? = null) { // Presenta el diálogo de confirmación para el usuario seleccionado.
        MaterialAlertDialogBuilder(requireContext()) // Construye un diálogo Material con el contexto de la pantalla actual.
            .setTitle(R.string.dialeg_titol) // Define el título localizado del diálogo.
            .setMessage(getString(R.string.dialeg_text_usuari, usuari.nom)) // Explica qué usuario se eliminará.
            .setNegativeButton(R.string.cancellar) { _, _ -> // Registra la acción de cancelar la eliminación.
                posicioSwipe?.let { adapter.notifyItemChanged(it) } // Si se inició con swipe, redibuja la fila para quitar su estado deslizado.
            } // Finaliza el manejador del botón cancelar.
            .setOnCancelListener { // También restaura la fila si se cierra el diálogo con Atrás o tocando fuera.
                posicioSwipe?.let { adapter.notifyItemChanged(it) } // Redibuja la fila solo cuando el diálogo venía de un swipe.
            } // Finaliza el listener de cierre del diálogo.
            .setPositiveButton(R.string.esborrar) { _, _ -> // Registra la confirmación de borrado.
                viewModel.eliminar(usuari, filtreViewModel.filtre.value ?: FiltreUsuaris())
            } // Finaliza el manejador del botón de confirmar.
            .show() // Presenta el diálogo en pantalla.
    } // Finaliza la creación y presentación del diálogo.

    private fun avisa(text: String) { // Muestra un mensaje breve y lo registra para diagnóstico.
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show() // Presenta el mensaje durante un tiempo breve.
        Log.d("Usuaris", text) // Escribe el mensaje en Logcat bajo la etiqueta «Usuaris».
    } // Finaliza la presentación y registro del aviso.
} // Finaliza la declaración de UsuarisFragment.
