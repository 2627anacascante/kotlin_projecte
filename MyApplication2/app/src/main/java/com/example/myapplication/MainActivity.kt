package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.commit
import com.example.myapplication.activities.SplashActivity
import com.example.myapplication.fragments.LoginFragment

/**
 * Única Activity de l'app: allotja tots els fragments dins fragmentContainerView.
 * Cada fragment gestiona la seva pròpia navegació (parentFragmentManager).
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            if (intent.getBooleanExtra(EXTRA_SKIP_SPLASH, false)) {
                supportFragmentManager.commit {
                    setReorderingAllowed(true)
                    replace(R.id.fragmentContainerView, LoginFragment())
                }
            } else {
                startActivity(Intent(this, SplashActivity::class.java))
                finish()
            }
        }
    }

    companion object {
        const val EXTRA_SKIP_SPLASH = "skip_splash"
    }
}
