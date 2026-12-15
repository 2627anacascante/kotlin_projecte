package com.example.myapplication.jsonserverdb

import com.example.myapplication.Questionari
import com.example.myapplication.Usuari
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.PUT

interface UService {

    @GET("usuaris")
    suspend fun llistaUsuaris(): Response<List<Usuari>>

    @GET("usuaris/{idusuari}")
    suspend fun getUsuari(@Path("idusuari") idusuari: Int): Response<Usuari>

    @DELETE("usuaris/{idusuari}")
    suspend fun deleteUsuari(@Path("idusuari") idusuari: Int): Response<Unit>

    @PUT("usuaris/{idusuari}")
    suspend fun updateUsuari(@Path("idusuari") idusuari: Int, @Body usuari: Usuari): Response<Usuari>

    @POST("usuaris")
    suspend fun afegirUsuari(@Body usuari: Usuari): Response<Usuari>

    @GET("questionaris")
    suspend fun llistaQuestionaris(): Response<List<Questionari>>

    @GET("questionaris/{idquestionari}")
    suspend fun getQuestionari(@Path("idquestionari") idquestionari: Int): Response<Questionari>

    @PUT("questionaris/{idquestionari}")
    suspend fun updateQuestionari(@Path("idquestionari") idquestionari: Int, @Body questionari: Questionari):
            Response<Questionari>

    @DELETE("questionaris/{idquestionari}")
    suspend fun deleteQuestionari(@Path("idquestionari") idquestionari: Int): Response<Unit>

    @POST("questionaris")
    suspend fun afegirQuestionari(@Body questionari: Questionari): Response<Questionari>
}