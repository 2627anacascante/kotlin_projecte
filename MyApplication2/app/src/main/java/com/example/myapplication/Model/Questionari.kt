package com.example.myapplication

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
/** Model de dades d'un qüestionari i les preguntes creades per l'usuari. */
@Parcelize
data class Questionari(
    val id: Int,
    val titol: String,
    val preguntes: Int,
    val ambit: Ambit,
    val contingutPreguntes: List<String> = emptyList()
): Parcelable

/**
 * Dades de prova en memòria, igual que RepositoriUsuaris: viuen aquí perquè
 * cada cop que naveguem es crea un QuestionarisFragment nou.
 */
object RepositoriQuestionaris {
    val questionaris = mutableListOf(
        Questionari(1, "Qüestionari ESO", 8, Ambit.EDUCACIO),
        Questionari(2, "Qüestionari Batxillerat", 10, Ambit.SANITAT),
        Questionari(3, "Qüestionari FP", 6, Ambit.ENGINYERIA)
    )

    fun afegir(titol: String, ambit: Ambit, preguntes: List<String>) {
        questionaris.add(
            Questionari(
                (questionaris.maxOfOrNull { it.id } ?: 0) + 1,
                titol,
                preguntes.size,
                ambit,
                preguntes.toList()
            )
        )
    }

    fun editar(index: Int, titol: String, ambit: Ambit, preguntes: List<String>): Boolean {
        if (index !in questionaris.indices) return false
        questionaris[index] = Questionari(questionaris[index].id, titol, preguntes.size, ambit, preguntes.toList())
        return true
    }
}
