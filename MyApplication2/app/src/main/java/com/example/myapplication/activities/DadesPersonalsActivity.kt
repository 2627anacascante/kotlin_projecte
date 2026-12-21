package com.example.myapplication.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.DadesPersonalsFragment

/** ACTIVITY: allotja DadesPersonalsFragment (no té ViewModel). */
class DadesPersonalsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, DadesPersonalsFragment())
            }
        }
    }

    /** S'utilitza tant per la fletxa d'enrere com pel botó Guardar. */
    fun tancar() = finish()
}
