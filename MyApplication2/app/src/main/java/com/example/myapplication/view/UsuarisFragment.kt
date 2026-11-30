package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class UsuarisFragment : Fragment(R.layout.fragment_usuaris) {

    private val viewModel: UsuarisViewModel by activityViewModels()

    private lateinit var adapter: UsuarisAdapter
    private lateinit var llista: RecyclerView
    private lateinit var barra: MaterialToolbar
    private lateinit var franjaFiltre: View
    private lateinit var txtResum: TextView
    private lateinit var txtBuida: TextView
    private lateinit var btnTreureFiltre: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initComponents(view)
        setupRecyclerView()
        setupListeners()
        observeViewModel()
        configurarBarraInferior(view, R.id.nav_usuaris)
    }

    private fun initComponents(view: View) {
        llista = view.findViewById(R.id.llista)
        barra = view.findViewById(R.id.barra)
        franjaFiltre = view.findViewById(R.id.franjaFiltre)
        txtResum = view.findViewById(R.id.txtResumFiltre)
        txtBuida = view.findViewById(R.id.txtLlistaBuida)
        btnTreureFiltre = view.findViewById(R.id.btnTreureFiltre)
    }

    private fun setupRecyclerView() {
        adapter = UsuarisAdapter(
            emptyList(),
            alModificar = { usuari -> navegarA(UsuariFragment.editar(usuari.id)) },
            alEsborrar = { usuari -> confirmarEsborrar(usuari) }
        )
        llista.layoutManager = LinearLayoutManager(requireContext())
        llista.adapter = adapter

        // Lliscar una fila cap a un costat per esborrar-la
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val posicio = viewHolder.bindingAdapterPosition
                if (posicio == RecyclerView.NO_POSITION) return
                confirmarEsborrar(adapter.usuariA(posicio), posicio)
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(llista)
    }

    private fun setupListeners() {
        btnTreureFiltre.setOnClickListener { viewModel.netejarFiltre() }

        val cerca = barra.menu.findItem(R.id.accio_cerca).actionView as SearchView
        cerca.queryHint = getString(R.string.hint_cerca)
        val textActual = viewModel.filtre.value?.text.orEmpty()
        if (textActual.isNotEmpty()) {
            barra.menu.findItem(R.id.accio_cerca).expandActionView()
            cerca.setQuery(textActual, false)
        }
        // És un "object" i no una lambda perquè la interfície té DOS mètodes
        cerca.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                cerca.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.canviaText(newText.orEmpty())
                return true
            }
        })

        barra.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.accio_afegir -> navegarA(UsuariFragment.nou())
                R.id.accio_menu -> mostrarMenuPrincipal(barra)
            }
            true
        }
    }

    private fun observeViewModel() {
        viewModel.usuaris.observe(viewLifecycleOwner) { usuaris ->
            adapter.updateList(usuaris)
            txtBuida.isVisible = usuaris.isEmpty()
            txtResum.text = getString(R.string.resum_filtre, usuaris.size, viewModel.total.value ?: 0)
        }
        viewModel.filtre.observe(viewLifecycleOwner) { filtre ->
            franjaFiltre.isVisible = filtre.esActiu
        }
        viewModel.accioEvent.observe(viewLifecycleOwner) { accio ->
            val missatge = when (accio) {
                UsuarisViewModel.AccioUsuari.AFEGIT -> R.string.toast_usuari_afegit
                UsuarisViewModel.AccioUsuari.MODIFICAT -> R.string.toast_usuari_modificat
                UsuarisViewModel.AccioUsuari.ELIMINAT -> R.string.toast_usuari_eliminat
                UsuarisViewModel.AccioUsuari.NONE -> null
            }
            if (missatge != null) {
                avisa(getString(missatge))
                viewModel.resetEvent()
            }
        }
    }

    /** posicioSwipe només arriba des del swipe: si es cancel·la, es torna a pintar la fila. */
    private fun confirmarEsborrar(usuari: Usuari, posicioSwipe: Int? = null) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialeg_titol)
            .setMessage(getString(R.string.dialeg_text_usuari, usuari.nom))
            .setNegativeButton(R.string.cancellar) { _, _ ->
                posicioSwipe?.let { adapter.notifyItemChanged(it) }
            }
            .setOnCancelListener {
                posicioSwipe?.let { adapter.notifyItemChanged(it) }
            }
            .setPositiveButton(R.string.esborrar) { _, _ -> viewModel.eliminar(usuari) }
            .show()
    }

    private fun avisa(text: String) {
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show()
        Log.d("Usuaris", text)
    }
}
