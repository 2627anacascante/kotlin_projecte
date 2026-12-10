package com.example.myapplication.jsonserverdb

import androidx.compose.ui.graphics.vector.Path
import com.example.myapplication.Questionari
import com.example.myapplication.Usuari
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface UService {

    @GET("/usuaris/{idusuari}")
    suspend fun llistaUsuaris(@Path("idusuari") idusuari: Int): Response<List<Usuari>>

    @DELETE("/usuaris/{idusuari}")
    suspend fun deleteUsuari(@Path("idusuari") idusuari: Int): Response<Unit>

    @POST("/usuaris")
    suspend fun afegirUsuari(@Body usuari: Usuari): Response<Usuari>

    @GET("/questionaris/{idquestionari}")
    suspend fun llistaQuestionaris(@Path("idquestionari") idquestionari: Int): Response<List<Questionari>>
}