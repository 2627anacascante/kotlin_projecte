package com.example.myapplication.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.QuestionarisFragment
import com.example.myapplication.viewmodel.QuestionarisViewModel

/** ACTIVITY: allotja QuestionarisFragment (llista) amb el seu propi QuestionarisViewModel. */
class QuestionarisActivity : AppCompatActivity() {

    val viewModel: QuestionarisViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        aplicarInsetsSistema()
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, QuestionarisFragment())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.carregarQuestionaris()
    }

    fun onAddQuestionnaire() {
        startActivity(FormulariQuestionariActivity.nou(this))
    }

    fun onOpenQuestionnaire(id: Int) {
        startActivity(QuestionariActivity.detall(this, id))
    }

    fun onOpenMenu() = startActivity(Intent(this, MenuActivity::class.java))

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

    fun onShowUsuaris() {
        startActivity(
            Intent(this, UsuarisActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    fun onShowFiltre() {
        startActivity(
            Intent(this, FiltreActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }
}
