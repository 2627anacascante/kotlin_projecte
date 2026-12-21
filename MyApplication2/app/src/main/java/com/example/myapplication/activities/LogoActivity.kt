package com.example.myapplication.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.LogoFragment

/** ACTIVITY: allotja LogoFragment (no té ViewModel). */
class LogoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, LogoFragment())
            }
        }
    }

    fun onEnter() {
        startActivity(Intent(this, LoginActivity::class.java))
    }
}
