package com.example.myapplication

data class FiltreUsuaris(
    val text: String = "",
    val edatMin: Int = EDAT_MIN,
    val edatMax: Int = EDAT_MAX,
    val ambit: Ambit? = null
) {
    /** true si algun criteri és diferent del valor per defecte. */
    val esActiu: Boolean
        get() = text.isNotBlank() || edatMin > EDAT_MIN || edatMax < EDAT_MAX || ambit != null

    /** Un usuari passa el filtre si compleix ELS TRES criteris alhora. */
    fun compleix(usuari: Usuari): Boolean =
        (text.isBlank() || usuari.nom.contains(text.trim(), ignoreCase = true)) &&
            usuari.edat in edatMin..edatMax &&
            (ambit == null || usuari.ambit == ambit)

    companion object {
        const val EDAT_MIN = 12
        const val EDAT_MAX = 99
    }
}
