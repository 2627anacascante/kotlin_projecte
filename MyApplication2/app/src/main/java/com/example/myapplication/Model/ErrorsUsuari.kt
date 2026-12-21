package com.example.myapplication.model

data class ErrorsUsuari( // Agrupa los errores de validación que puede mostrar el formulario.
    val nom: Int? = null, // Guarda el recurso del error del nombre; null significa que es válido.
    val edat: Int? = null, // Guarda el recurso del error de edad; null significa que es válida.
    val estudis: Int? = null, // Guarda el recurso del error de estudios; null significa que son válidos.
    val ambit: Int? = null // Guarda el recurso del error de ámbito; null significa que se eligió uno.
) // Finaliza el modelo de errores del formulario.