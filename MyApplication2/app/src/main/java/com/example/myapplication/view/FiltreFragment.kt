package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.chip.ChipGroup
import com.google.android.material.slider.RangeSlider
import com.google.android.material.textfield.TextInputLayout

class FiltreFragment : Fragment(R.layout.fragment_filtre) {

    private val viewModel: UsuarisViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tilNom = view.findViewById<TextInputLayout>(R.id.tilNomFiltre)
        val sliderEdat = view.findViewById<RangeSlider>(R.id.sliderEdat)
        val txtRang = view.findViewById<TextView>(R.id.txtRangEdat)
        val chipsAmbit = view.findViewById<ChipGroup>(R.id.chipsAmbit)

        // La primera vegada, mostrar el filtre que ja hi ha aplicat
        if (savedInstanceState == null) {
            mostraFiltre(viewModel.filtre.value ?: FiltreUsuaris(), tilNom, sliderEdat, chipsAmbit)
        }

        mostraRang(sliderEdat, txtRang)
        sliderEdat.addOnChangeListener { slider, _, _ -> mostraRang(slider, txtRang) }

        view.findViewById<Button>(R.id.btnAplicar).setOnClickListener {
            val (min, max) = sliderEdat.values.map { it.toInt() }
            viewModel.aplicarFiltre(
                FiltreUsuaris(
                    text = tilNom.textEscrit().trim(),
                    edatMin = min,
                    edatMax = max,
                    ambit = chipsAmbit.ambitMarcat()
                )
            )
            navegarAPrincipal(UsuarisFragment())
        }
        view.findViewById<Button>(R.id.btnNetejar).setOnClickListener {
            viewModel.netejarFiltre()
            mostraFiltre(FiltreUsuaris(), tilNom, sliderEdat, chipsAmbit)
        }

        configurarBarraInferior(view, R.id.nav_filtre)
    }

    private fun mostraFiltre(
        filtre: FiltreUsuaris,
        tilNom: TextInputLayout,
        sliderEdat: RangeSlider,
        chipsAmbit: ChipGroup
    ) {
        tilNom.editText?.setText(filtre.text)
        sliderEdat.values = listOf(filtre.edatMin.toFloat(), filtre.edatMax.toFloat())
        chipsAmbit.marcaAmbit(filtre.ambit)
    }

    private fun mostraRang(slider: RangeSlider, txtRang: TextView) {
        val (min, max) = slider.values.map { it.toInt() }
        txtRang.text = getString(R.string.rang_edat, min, max)
    }
}
