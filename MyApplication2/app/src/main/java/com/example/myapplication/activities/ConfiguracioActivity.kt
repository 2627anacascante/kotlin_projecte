package com.example.myapplication.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.ConfiguracioFragment

/** ACTIVITY: allotja ConfiguracioFragment (no té ViewModel, encara no es desen preferències). */
class ConfiguracioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, ConfiguracioFragment())
            }
        }
    }

    fun tornarEnrere() = finish()
}
