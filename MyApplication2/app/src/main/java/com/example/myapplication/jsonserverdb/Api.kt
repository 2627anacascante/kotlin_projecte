package com.example.myapplication.jsonserverdb // Indica el paquete donde se define la configuración de acceso a la API.

import com.google.gson.GsonBuilder // Permite crear y configurar el conversor JSON de Gson.
import retrofit2.Retrofit // Proporciona el cliente que construye las llamadas HTTP definidas en UService.
import retrofit2.converter.gson.GsonConverterFactory // Convierte entre JSON y los modelos Kotlin usando Gson.


class Api { // Agrupa la creación y el acceso al servicio Retrofit.
    companion object { // Declara miembros compartidos por todas las instancias de Api.
        private var api: UService? = null // Guarda el servicio creado; null indica que aún no se ha inicializado.

        @Synchronized // Evita que varios hilos inicialicen el servicio simultáneamente.
        fun API(): UService { // Devuelve la instancia del servicio para realizar peticiones a la API.
            if (api == null) { // Solo construye Retrofit la primera vez que se solicita el servicio.

                val gsondateformat = GsonBuilder() // Crea un configurador de Gson para adaptar la lectura de JSON.
                    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss") // Define el formato de fecha y hora esperado por el servidor.
                    .create() // Construye el conversor Gson con el formato configurado.

                api = Retrofit.Builder() // Comienza a configurar el cliente Retrofit.
                    .addConverterFactory(GsonConverterFactory.create(gsondateformat)) // Añade Gson para convertir cuerpos JSON usando el formato de fecha anterior.
                    .baseUrl("http://82.70.72.145:3001/") // Define la dirección base a la que se añadirán las rutas de UService.
                    .build() // Crea el cliente Retrofit con la configuración establecida.
                    .create(UService::class.java) // Genera una implementación de UService a partir de sus anotaciones.
            } // Termina la inicialización condicional del servicio.
            return api!! // Devuelve el servicio; el operador !! indica que aquí se espera que ya no sea null.
        } // Termina la función que proporciona el servicio.
    } // Termina el objeto compartido de la clase.
} // Termina la clase Api.