package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputLayout

/** Pantalla d'edició d'un qüestionari existent. */
class EditarQuestionariFragment : Fragment(R.layout.fragment_crear_questionari) {

    private val campsPreguntes = mutableListOf<TextInputLayout>()
    private lateinit var tilTitol: TextInputLayout
    private lateinit var contenidorPreguntes: LinearLayout
    private lateinit var chipsAmbit: ChipGroup

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarFletxaEnrere(view)
        view.findViewById<MaterialToolbar>(R.id.barra).title =
            getString(R.string.titol_editar_questionari)

        campsPreguntes.clear()
        tilTitol = view.findViewById(R.id.tilTitolQuestionari)
        contenidorPreguntes = view.findViewById(R.id.contenidorPreguntes)
        chipsAmbit = view.findViewById(R.id.chipsAmbitQuestionari)

        val index = arguments?.getInt(ARG_INDEX, SENSE_INDEX) ?: SENSE_INDEX
        val questionari = RepositoriQuestionaris.questionaris
            .getOrNull(index)

        if (savedInstanceState == null && questionari != null) {
            tilTitol.editText?.setText(questionari.titol)
            chipsAmbit.marcaAmbit(questionari.ambit)

            val preguntesGuardades = questionari.contingutPreguntes
            if (preguntesGuardades.isEmpty()) {
                afegirCampPregunta()
            } else {
                preguntesGuardades.forEach(::afegirCampPregunta)
            }
        } else if (savedInstanceState != null) {
            val preguntes = savedInstanceState.getStringArrayList(ESTAT_PREGUNTES)
            if (preguntes.isNullOrEmpty()) afegirCampPregunta()
            else preguntes.forEach(::afegirCampPregunta)
        } else {
            afegirCampPregunta()
        }

        view.findViewById<Button>(R.id.btnAfegirPregunta).setOnClickListener {
            afegirCampPregunta()
            val scroll = view.findViewById<ScrollView>(R.id.scrollQuestionari)
            scroll.post { scroll.smoothScrollTo(0, contenidorPreguntes.bottom) }
        }

        view.findViewById<Button>(R.id.btnGuardar).setOnClickListener {
            guardarQuestionari(index)
        }
    }

    private fun afegirCampPregunta(textInicial: String = "") {
        val camp = layoutInflater.inflate(
            R.layout.item_pregunta_questionari,
            contenidorPreguntes,
            false
        ) as TextInputLayout
        camp.id = View.generateViewId()
        camp.editText?.id = View.generateViewId()
        camp.hint = getString(R.string.hint_pregunta_questionari, campsPreguntes.size + 1)
        camp.editText?.setText(textInicial)
        contenidorPreguntes.addView(camp)
        campsPreguntes.add(camp)
    }

    private fun guardarQuestionari(index: Int) {
        val titol = tilTitol.textEscrit().trim()
        tilTitol.error = if (titol.isEmpty()) getString(R.string.error_obligatori) else null

        val ambit = chipsAmbit.ambitMarcat()
        view?.findViewById<View>(R.id.txtErrorAmbitQuestionari)?.visibility =
            if (ambit == null) View.VISIBLE else View.GONE

        val preguntes = campsPreguntes.map { camp ->
            val pregunta = camp.textEscrit().trim()
            camp.error = if (pregunta.isEmpty()) getString(R.string.error_obligatori) else null
            pregunta
        }

        if (titol.isEmpty() || ambit == null || preguntes.any(String::isEmpty)) return

        val desat = RepositoriQuestionaris.editar(index, titol, ambit, preguntes)
        if (!desat) return

        Toast.makeText(
            requireContext(),
            getString(R.string.toast_modificat, titol),
            Toast.LENGTH_SHORT
        ).show()
        tornarEnrere()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putStringArrayList(
            ESTAT_PREGUNTES,
            ArrayList(campsPreguntes.map { it.textEscrit() })
        )
        super.onSaveInstanceState(outState)
    }

    companion object {
        private const val ARG_INDEX = "index_questionari"
        private const val SENSE_INDEX = -1
        private const val ESTAT_PREGUNTES = "preguntes_questionari_editades"

        fun editar(questionari: Questionari) = EditarQuestionariFragment().apply {
            arguments = bundleOf(
                ARG_INDEX to RepositoriQuestionaris.questionaris.indexOf(questionari)
            )
        }
    }
}
