package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.chip.ChipGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class QuestionarisFragment : Fragment(R.layout.fragment_questionaris) {

    private lateinit var adapter: QuestionarisAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Llista: l'Adapter rep les dades i les funcions que atenen els events
        adapter = QuestionarisAdapter(
            ::editarQuestionari,
            ::esborrarQuestionari
        )
        val chipsFiltre = view.findViewById<ChipGroup>(R.id.chipsFiltreQuestionaris)
        chipsFiltre.check(idChipAmbit(RepositoriQuestionaris.ambitFiltrat))
        actualitzaLlista(chipsFiltre)
        view.findViewById<RecyclerView>(R.id.llista).adapter = adapter
        chipsFiltre.setOnCheckedStateChangeListener { group, _ ->
            RepositoriQuestionaris.ambitFiltrat = group.ambitMarcat()
            actualitzaLlista(chipsFiltre)
        }

        // Barra superior: + crea un qüestionari nou, ⋮ obre el menú d'opcions
        val barra = view.findViewById<MaterialToolbar>(R.id.barra)
        barra.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.accio_afegir -> navegarA(CrearQuestionariFragment())
                R.id.accio_menu -> mostrarMenuPrincipal(barra)
            }
            true
        }

        configurarBarraInferior(view, R.id.nav_questionaris)
    }

    private fun editarQuestionari(questionari: Questionari) {
        navegarA(EditarQuestionariFragment.editar(questionari))
    }

    private fun esborrarQuestionari(questionari: Questionari) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialeg_titol_questionari)
            .setMessage(R.string.dialeg_missatge)
            .setNegativeButton(R.string.cancellar, null)
            .setPositiveButton(R.string.esborrar) { _, _ ->
                RepositoriQuestionaris.questionaris.remove(questionari)
                adapter.eliminar(questionari)
                avisa(R.string.toast_eliminat, questionari.titol)
            }
            .show()
    }

    private fun actualitzaLlista(chipsFiltre: ChipGroup) {
        val ambit = chipsFiltre.ambitMarcat()
        adapter.mostra(
            RepositoriQuestionaris.questionaris.filter { ambit == null || it.ambit == ambit }
        )
    }

    private fun idChipAmbit(ambit: Ambit?): Int = when (ambit) {
        Ambit.INFORMATICA -> R.id.chipInformatica
        Ambit.SANITAT -> R.id.chipSanitat
        Ambit.EDUCACIO -> R.id.chipEducacio
        Ambit.ART -> R.id.chipArt
        Ambit.ENGINYERIA -> R.id.chipEnginyeria
        null -> R.id.chipTotsQuestionaris
    }

    /** Mostra un Toast i escriu el mateix missatge al Logcat (filtra per "Questionaris"). */
    private fun avisa(missatge: Int, nom: String) {
        val text = getString(missatge, nom)
        Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show()
        Log.d("Questionaris", text)
    }
}
