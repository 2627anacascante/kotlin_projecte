package com.example.myapplication.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat.startActivity
import androidx.fragment.app.commit
import com.example.myapplication.activities.AjudaInicialActivity
import com.example.myapplication.RegistreViewModel
import com.example.myapplication.R
import com.example.myapplication.fragments.RegistreFragment

/** ACTIVITY: allotja RegistreFragment i té el seu propi RegistreViewModel (no compartit). */
class RegistreActivity : AppCompatActivity() {

    val viewModel: RegistreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, RegistreFragment())
            }
        }
    }

    fun onCreateAccount(
        usuari: String,
        nom: String,
        cognoms: String,
        contrasenya: String,
        telefon: String,
        email: String
    ) {
        viewModel.crearCompte(usuari, nom, cognoms, contrasenya, telefon, email)
    }

    fun onReturnToLogin() = finish()

    /** No tanca aquesta pantalla: en tornar enrere des de l'ajuda inicial es recupera el registre. */
    fun onRegisterSuccess() {
        startActivity(Intent(this, AjudaInicialActivity::class.java))
    }
}
