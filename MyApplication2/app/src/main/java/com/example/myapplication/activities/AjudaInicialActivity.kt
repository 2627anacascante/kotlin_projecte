package com.example.myapplication.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.AjudaInicialFragment

/** ACTIVITY: allotja AjudaInicialFragment (no té ViewModel). */
class AjudaInicialActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, AjudaInicialFragment())
            }
        }
    }

    /** Destí de primer nivell: aquesta pantalla sempre acaba portant a la llista d'usuaris. */
    fun onContinue() {
        startActivity(
            Intent(this, UsuarisActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
