package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputLayout

class CrearQuestionariFragment : Fragment(R.layout.fragment_crear_questionari) {

    private val campsPreguntes = mutableListOf<TextInputLayout>()
    private lateinit var tilTitol: TextInputLayout
    private lateinit var contenidorPreguntes: LinearLayout
    private lateinit var chipsAmbit: ChipGroup

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarFletxaEnrere(view)

        campsPreguntes.clear()
        tilTitol = view.findViewById(R.id.tilTitolQuestionari)
        contenidorPreguntes = view.findViewById(R.id.contenidorPreguntes)
        chipsAmbit = view.findViewById(R.id.chipsAmbitQuestionari)

        val preguntesDesades = savedInstanceState?.getStringArrayList(ESTAT_PREGUNTES)
        if (preguntesDesades.isNullOrEmpty()) {
            afegirCampPregunta()
        } else {
            preguntesDesades.forEach(::afegirCampPregunta)
        }

        view.findViewById<Button>(R.id.btnAfegirPregunta).setOnClickListener {
            afegirCampPregunta()
            val scroll = view.findViewById<ScrollView>(R.id.scrollQuestionari)
            scroll.post { scroll.smoothScrollTo(0, contenidorPreguntes.bottom) }
        }
        view.findViewById<Button>(R.id.btnGuardar).setOnClickListener {
            guardarQuestionari()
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

    private fun guardarQuestionari() {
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

        RepositoriQuestionaris.afegir(titol, ambit, preguntes)
        Toast.makeText(
            requireContext(),
            getString(R.string.toast_questionari_afegit, titol),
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
        private const val ESTAT_PREGUNTES = "preguntes_questionari"
    }
}
