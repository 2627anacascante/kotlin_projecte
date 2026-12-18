package com.example.myapplication.jsonserverdb // Agrupa la interfaz que define las llamadas HTTP del servidor JSON.

import com.example.myapplication.Questionari // Importa el modelo usado para enviar y recibir cuestionarios.
import com.example.myapplication.Usuari // Importa el modelo usado para enviar y recibir usuarios.
import retrofit2.Response // Representa la respuesta HTTP completa, con estado, cabeceras y cuerpo.
import retrofit2.http.Body // Marca un parámetro como cuerpo de la petición HTTP.
import retrofit2.http.DELETE // Anota métodos que envían peticiones HTTP DELETE.
import retrofit2.http.GET // Anota métodos que envían peticiones HTTP GET.
import retrofit2.http.POST // Anota métodos que envían peticiones HTTP POST.
import retrofit2.http.Path // Sustituye una parte variable de la ruta con un parámetro del método.
import retrofit2.http.PUT // Anota métodos que envían peticiones HTTP PUT.

interface UService { // Define las operaciones de red que Retrofit implementará para la API.

    @GET("usuaris") // Define un GET al endpoint «usuaris» para obtener la colección de usuarios.
    suspend fun llistaUsuaris(): Response<List<Usuari>> // Ejecuta la llamada de forma suspendible y devuelve una lista en el cuerpo.

    @GET("usuaris/{idusuari}") // Define un GET a la ruta de un usuario específico.
    suspend fun getUsuari(@Path("idusuari") idusuari: Int): Response<Usuari> // Inserta el ID en la ruta y devuelve los datos del usuario.

    @DELETE("usuaris/{idusuari}") // Define un DELETE para eliminar el usuario identificado en la ruta.
    suspend fun deleteUsuari(@Path("idusuari") idusuari: Int): Response<Unit> // Envía el ID y espera una respuesta sin cuerpo tipado.

    @PUT("usuaris/{idusuari}") // Define un PUT para reemplazar o actualizar el usuario indicado.
    suspend fun updateUsuari(@Path("idusuari") idusuari: Int, @Body usuari: Usuari): Response<Usuari> // Envía el ID en la ruta y el usuario serializado en el cuerpo.

    @POST("usuaris") // Define un POST para crear un usuario nuevo.
    suspend fun afegirUsuari(@Body usuari: Usuari): Response<Usuari> // Envía el usuario en el cuerpo y devuelve el usuario creado.

    @GET("questionaris") // Define un GET al endpoint «questionaris» para obtener la colección de cuestionarios.
    suspend fun llistaQuestionaris(): Response<List<Questionari>> // Ejecuta la llamada y devuelve los cuestionarios recibidos.

    @GET("questionaris/{idquestionari}") // Define un GET a la ruta del cuestionario solicitado.
    suspend fun getQuestionari(@Path("idquestionari") idquestionari: Int): Response<Questionari> // Inserta el ID en la ruta y devuelve el cuestionario.

    @PUT("questionaris/{idquestionari}") // Define un PUT para actualizar el cuestionario identificado.
    suspend fun updateQuestionari(@Path("idquestionari") idquestionari: Int, @Body questionari: Questionari): // Envía el ID en la ruta y los nuevos datos en el cuerpo.
            Response<Questionari> // Devuelve el estado HTTP y, si existe, el cuestionario actualizado.

    @DELETE("questionaris/{idquestionari}") // Define un DELETE para eliminar el cuestionario de esa ruta.
    suspend fun deleteQuestionari(@Path("idquestionari") idquestionari: Int): Response<Unit> // Envía el ID y devuelve la respuesta sin cuerpo tipado.

    @POST("questionaris") // Define un POST para crear un cuestionario nuevo.
    suspend fun afegirQuestionari(@Body questionari: Questionari): Response<Questionari> // Envía los datos en el cuerpo y devuelve el cuestionario creado.
} // Finaliza la interfaz de endpoints de la API.