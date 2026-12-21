package com.example.myapplication.fragments

import com.example.myapplication.Ambit
import com.example.myapplication.R
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputLayout

/* VIEW — Funcions d'extensió per als camps de text de Material. */

/** Retorna el text escrit dins la caixa, o "" si està buida. */
fun TextInputLayout.textEscrit(): String =
    editText?.text?.toString() ?: ""

/** Mostra el missatge d'error (id d'un string) o l'amaga si és null. */
fun TextInputLayout.mostraError(idMissatge: Int?) {
    error = if (idMissatge == null) null else context.getString(idMissatge)
}

/** Àmbit del chip marcat, o null si no n'hi ha cap marcat. */
fun ChipGroup.ambitMarcat(): Ambit? = when (checkedChipId) {
    R.id.chipInformatica -> Ambit.INFORMATICA
    R.id.chipSanitat -> Ambit.SANITAT
    R.id.chipEducacio -> Ambit.EDUCACIO
    R.id.chipArt -> Ambit.ART
    R.id.chipEnginyeria -> Ambit.ENGINYERIA
    else -> null
}

/** Marca el chip d'aquest àmbit; si és null, els desmarca tots. */
fun ChipGroup.marcaAmbit(ambit: Ambit?) {
    when (ambit) {
        Ambit.INFORMATICA -> check(R.id.chipInformatica)
        Ambit.SANITAT -> check(R.id.chipSanitat)
        Ambit.EDUCACIO -> check(R.id.chipEducacio)
        Ambit.ART -> check(R.id.chipArt)
        Ambit.ENGINYERIA -> check(R.id.chipEnginyeria)
        null -> clearCheck()
    }
}

/** ViewModel compartit entre fragments mentre visquin dins la mateixa Activity (hi ha una única Activity a l'app). */
inline fun <reified VM : ViewModel> Fragment.appViewModels(): Lazy<VM> =
    lazy(LazyThreadSafetyMode.NONE) {
        ViewModelProvider(
            requireActivity(),
            ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application)
        )[VM::class.java]
    }

