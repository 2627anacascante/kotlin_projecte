package com.example.myapplication.activities

import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.R

fun AppCompatActivity.aplicarInsetsSistema() {
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
        insets
    }
}
