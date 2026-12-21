package com.example.myapplication

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize


@Parcelize
data class Usuari(
    val id: Int,
    val nom: String,
    val estudis: String,
    @field:SerializedName("ambit")
    val ambit: Ambit,
    val edat: Int,
    val interessos: String? = "",
    val perfil: String? = ""
)
    : Parcelable

/** MODEL — La llista COMPLETA d'usuaris. Només la modifica el ViewModel. */
object RepositoriUsuaris {

    private val usuaris = mutableListOf(
        Usuari(1, "Pep", "FP", Ambit.INFORMATICA, 27),
        Usuari(2, "Marta", "Batxillerat", Ambit.SANITAT, 17),
        Usuari(3, "Joan", "ESO", Ambit.ART, 15),
        Usuari(4, "Laia", "Grau", Ambit.EDUCACIO, 22),
        Usuari(5, "Nil", "FP", Ambit.ENGINYERIA, 19),
        Usuari(6, "Aina", "Batxillerat", Ambit.INFORMATICA, 18)
    )

    private var nextId = 7

    /** Retorna l'id actual i després l'incrementa: 7, 8, 9... */
    fun getNextId(): Int = nextId++

    /** Una CÒPIA de la llista: ningú la pot modificar des de fora. */
    fun tots(): List<Usuari> = usuaris.toList()

    fun getUsuariById(id: Int): Usuari? = usuaris.find { it.id == id }

    fun afegir(usuari: Usuari) {
        usuaris.add(usuari)
    }

    fun modificar(usuari: Usuari) {
        val posicio = usuaris.indexOfFirst { it.id == usuari.id }
        if (posicio != -1) usuaris[posicio] = usuari
    }

    fun eliminar(id: Int) {
        usuaris.removeAll { it.id == id }
    }
}
