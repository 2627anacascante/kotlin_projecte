package com.example.myapplication.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.LoginViewModel
import com.example.myapplication.R
import com.example.myapplication.fragments.LoginFragment

/** ACTIVITY: allotja LoginFragment i té el seu propi LoginViewModel (no compartit). */
class LoginActivity : AppCompatActivity() {

    val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, LoginFragment())
            }
        }
    }

    fun onLogin(usuari: String, contrasenya: String) {
        viewModel.entrar(usuari, contrasenya)
    }

    fun onRegister() {
        startActivity(Intent(this, RegistreActivity::class.java))
    }

    /** Destí de primer nivell: buida la pila de tasques i mostra la llista d'usuaris. */
    fun onLoginSuccess() {
        startActivity(
            Intent(this, UsuarisActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
