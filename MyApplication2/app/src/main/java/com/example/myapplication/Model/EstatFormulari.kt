package com.example.myapplication.model

sealed class EstatFormulari { // Representa de forma excluyente los estados posibles del formulario.
    object Idle : EstatFormulari() // Indica que el formulario está inactivo o listo para editarse.
    object Desat : EstatFormulari() // Indica que el usuario se guardó correctamente.
    data class Error(val errors: ErrorsUsuari) : EstatFormulari() // Transporta los errores cuando la validación falla.
} // Finaliza la definición de estados del formulario.