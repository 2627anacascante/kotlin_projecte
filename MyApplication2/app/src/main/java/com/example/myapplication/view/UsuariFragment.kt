package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputLayout

class UsuariFragment : Fragment(R.layout.fragment_usuari) {

    private val viewModel: UsuarisViewModel by activityViewModels()

    private lateinit var barra: MaterialToolbar
    private lateinit var tilNom: TextInputLayout
    private lateinit var tilEdat: TextInputLayout
    private lateinit var tilEstudis: TextInputLayout
    private lateinit var chipsAmbit: ChipGroup
    private lateinit var txtErrorAmbit: TextView
    private lateinit var btnGuardar: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarFletxaEnrere(view)
        initComponents(view)

        // Si no hi ha id als arguments, és un usuari nou
        val id = arguments?.getInt(ARG_ID, SENSE_ID)?.takeIf { it != SENSE_ID }

        // Només la primera vegada: en girar el mòbil els camps ja es recorden
        if (savedInstanceState == null) {
            viewModel.preparaFormulari(id)
            omplirCamps(viewModel.usuariEnEdicio.value)
        }
        barra.title = getString(if (id == null) R.string.titol_nou_usuari else R.string.titol_editar_usuari)

        setupListeners()
        observeViewModel()
    }

    private fun initComponents(view: View) {
        barra = view.findViewById(R.id.barra)
        tilNom = view.findViewById(R.id.tilNom)
        tilEdat = view.findViewById(R.id.tilEdat)
        tilEstudis = view.findViewById(R.id.tilEstudis)
        chipsAmbit = view.findViewById(R.id.chipsAmbit)
        txtErrorAmbit = view.findViewById(R.id.txtErrorAmbit)
        btnGuardar = view.findViewById(R.id.btnGuardar)
    }

    private fun omplirCamps(usuari: Usuari?) {
        if (usuari == null) return
        tilNom.editText?.setText(usuari.nom)
        tilEdat.editText?.setText(usuari.edat.toString())
        tilEstudis.editText?.setText(usuari.estudis)
        chipsAmbit.marcaAmbit(usuari.ambit)
    }

    private fun setupListeners() {
        view?.findViewById<Button>(R.id.btnCrearQuestionari)?.setOnClickListener {
            navegarA(CrearQuestionariFragment())
        }

        btnGuardar.setOnClickListener {
            viewModel.guardar(
                nom = tilNom.textEscrit().trim(),
                edatText = tilEdat.textEscrit().trim(),
                estudis = tilEstudis.textEscrit().trim(),
                ambit = chipsAmbit.ambitMarcat()
            )
        }
    }

    private fun observeViewModel() {
        viewModel.estatFormulari.observe(viewLifecycleOwner) { estat ->
            when (estat) {
                is UsuarisViewModel.EstatFormulari.Idle -> mostraErrors(UsuarisViewModel.ErrorsUsuari())
                is UsuarisViewModel.EstatFormulari.Error -> mostraErrors(estat.errors)
                is UsuarisViewModel.EstatFormulari.Desat -> {
                    viewModel.resetEstat()
                    tornarEnrere() // el Toast el mostra la llista
                }
            }
        }
    }

    private fun mostraErrors(errors: UsuarisViewModel.ErrorsUsuari) {
        tilNom.mostraError(errors.nom)
        tilEdat.mostraError(errors.edat)
        tilEstudis.mostraError(errors.estudis)
        txtErrorAmbit.isVisible = errors.ambit != null
        errors.ambit?.let { txtErrorAmbit.setText(it) }
    }

    companion object {
        private const val ARG_ID = "id_usuari"
        private const val SENSE_ID = -1

        fun nou() = UsuariFragment()

        fun editar(id: Int) = UsuariFragment().apply {
            arguments = bundleOf(ARG_ID to id)
        }
    }
}
