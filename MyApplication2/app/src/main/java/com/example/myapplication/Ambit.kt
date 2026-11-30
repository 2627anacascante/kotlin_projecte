package com.example.myapplication

/**
 * MODEL — Els àmbits possibles d'un usuari.
 * Són un conjunt TANCAT de valors, per això fem servir una enum class.
 */
enum class Ambit(val nom: String) {
    INFORMATICA("Informàtica"),
    SANITAT("Sanitat"),
    EDUCACIO("Educació"),
    ART("Art i disseny"),
    ENGINYERIA("Enginyeria")
}
