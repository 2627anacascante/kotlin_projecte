package com.example.myapplication.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.MenuFragment

/** ACTIVITY: allotja MenuFragment (no té ViewModel). */
class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        aplicarInsetsSistema()
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, MenuFragment())
            }
        }
    }

    fun tornarEnrere() = finish()

    fun onOpenSettings() = startActivity(Intent(this, ConfiguracioActivity::class.java))
    fun onOpenPersonalData() = startActivity(Intent(this, DadesPersonalsActivity::class.java))
    fun onOpenHelp() = startActivity(Intent(this, AjudaActivity::class.java))

    fun onLogout() {
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
