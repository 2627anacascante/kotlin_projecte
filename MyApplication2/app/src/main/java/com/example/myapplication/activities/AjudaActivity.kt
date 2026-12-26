package com.example.myapplication.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat.startActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.AjudaFragment

/** ACTIVITY: allotja AjudaFragment i decideix la navegació (no té ViewModel). */
class AjudaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, AjudaFragment())
            }
        }
    }

    fun tornarEnrere() = finish()

    fun onShowHelp() {
        startActivity(Intent(this, AjudaInicialActivity::class.java))
    }
}
