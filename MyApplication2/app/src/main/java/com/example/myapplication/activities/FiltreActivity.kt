package com.example.myapplication.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.Ambit
import com.example.myapplication.FiltreUsuaris
import com.example.myapplication.R
import com.example.myapplication.fragments.FiltreFragment
import com.example.myapplication.viewmodel.FiltreViewModel

/** ACTIVITY: allotja FiltreFragment i té el seu propi FiltreViewModel (no compartit amb cap altra pantalla). */
class FiltreActivity : AppCompatActivity() {

    val viewModel: FiltreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            viewModel.aplicarFiltre(filtreFromIntent(intent))
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, FiltreFragment())
            }
        }
    }

    /** Aplica el filtre i mostra els resultats a la llista d'usuaris. */
    fun onApplyFilter(filtre: FiltreUsuaris) {
        startActivity(
            UsuarisActivity.ambFiltre(this, filtre)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    fun onClearFilter() {
        viewModel.netejarFiltre()
    }

    fun onShowUsuaris() {
        startActivity(
            Intent(this, UsuarisActivity::class.java)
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

    companion object {
        private const val EXTRA_TEXT = "filtre_text"
        private const val EXTRA_EDAT_MIN = "filtre_edat_min"
        private const val EXTRA_EDAT_MAX = "filtre_edat_max"
        private const val EXTRA_AMBIT = "filtre_ambit"

        /** Crea l'Intent per obrir aquesta pantalla amb un filtre ja establert (p. ex. des de UsuarisActivity). */
        fun ambFiltre(context: Context, filtre: FiltreUsuaris): Intent =
            Intent(context, FiltreActivity::class.java).putExtras(filtreExtras(filtre))

        fun filtreExtras(filtre: FiltreUsuaris): Bundle = Bundle().apply {
            putString(EXTRA_TEXT, filtre.text)
            putInt(EXTRA_EDAT_MIN, filtre.edatMin)
            putInt(EXTRA_EDAT_MAX, filtre.edatMax)
            putString(EXTRA_AMBIT, filtre.ambit?.name)
        }

        fun filtreFromIntent(intent: Intent): FiltreUsuaris {
            if (!intent.hasExtra(EXTRA_TEXT)) return FiltreUsuaris()
            return FiltreUsuaris(
                text = intent.getStringExtra(EXTRA_TEXT) ?: "",
                edatMin = intent.getIntExtra(EXTRA_EDAT_MIN, FiltreUsuaris.EDAT_MIN),
                edatMax = intent.getIntExtra(EXTRA_EDAT_MAX, FiltreUsuaris.EDAT_MAX),
                ambit = intent.getStringExtra(EXTRA_AMBIT)?.let { Ambit.valueOf(it) }
            )
        }
    }
}
