package com.example.myapplication.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.FiltreUsuaris
import com.example.myapplication.R
import com.example.myapplication.UsuarisViewModel
import com.example.myapplication.fragments.UsuarisFragment
import com.example.myapplication.viewmodel.FiltreViewModel

/**
 * ACTIVITY: allotja UsuarisFragment (llista i pantalla d'inici). Té el seu propi UsuarisViewModel
 * i el seu propi FiltreViewModel, no compartits amb cap altra pantalla.
 */
class UsuarisActivity : AppCompatActivity() {

    val viewModel: UsuarisViewModel by viewModels()
    val filtreViewModel: FiltreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        aplicarInsetsSistema()

        if (savedInstanceState == null) {
            filtreViewModel.aplicarFiltre(FiltreActivity.filtreFromIntent(intent))
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, UsuarisFragment())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.carregarUsuaris()
    }

    fun onAddUser() = startActivity(UsuariActivity.nou(this))

    fun onEditUser(id: Int) = startActivity(UsuariActivity.editar(this, id))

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

    fun onShowQuestionaris() {
        startActivity(
            Intent(this, QuestionarisActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    fun onShowFiltre() {
        startActivity(
            FiltreActivity.ambFiltre(this, filtreViewModel.filtre.value ?: FiltreUsuaris())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    companion object {
        fun ambFiltre(context: Context, filtre: FiltreUsuaris): Intent =
            Intent(context, UsuarisActivity::class.java).putExtras(FiltreActivity.filtreExtras(filtre))
    }
}
