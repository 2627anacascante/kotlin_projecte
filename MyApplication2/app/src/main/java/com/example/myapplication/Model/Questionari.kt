package com.example.myapplication

/** Model de dades d'un qüestionari i les preguntes creades per l'usuari. */
data class Questionari(
    val titol: String,
    val preguntes: Int,
    val ambit: Ambit,
    val contingutPreguntes: List<String> = emptyList()
)

/**
 * Dades de prova en memòria, igual que RepositoriUsuaris: viuen aquí perquè
 * cada cop que naveguem es crea un QuestionarisFragment nou.
 */
object RepositoriQuestionaris {
    var ambitFiltrat: Ambit? = null

    val questionaris = mutableListOf(
        Questionari("Qüestionari ESO", 8, Ambit.EDUCACIO),
        Questionari("Qüestionari Batxillerat", 10, Ambit.SANITAT),
        Questionari("Qüestionari FP", 6, Ambit.ENGINYERIA)
    )

    fun afegir(titol: String, ambit: Ambit, preguntes: List<String>) {
        questionaris.add(
            Questionari(titol, preguntes.size, ambit, preguntes.toList())
        )
    }

    fun editar(index: Int, titol: String, ambit: Ambit, preguntes: List<String>): Boolean {
        if (index !in questionaris.indices) return false
        questionaris[index] = Questionari(titol, preguntes.size, ambit, preguntes.toList())
        return true
    }
}
