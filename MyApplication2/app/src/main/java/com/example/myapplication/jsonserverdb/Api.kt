package com.example.myapplication.jsonserverdb

import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class Api {
    companion object {
        private var api: UService? = null

        @Synchronized
        fun API(): UService {
            if (api == null) {

                val gsondateformat = GsonBuilder()
                    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
                    .create()

                api = Retrofit.Builder()
                    .addConverterFactory(GsonConverterFactory.create(gsondateformat))
                    .baseUrl("http://82.70.72.145:3001/")
                    .build()
                    .create(UService::class.java)
            }
            return api!!
        }
    }
}