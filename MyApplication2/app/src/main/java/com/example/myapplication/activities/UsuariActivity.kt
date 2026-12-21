package com.example.myapplication.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.UsuarisViewModel
import com.example.myapplication.fragments.UsuariFragment

/** ACTIVITY: allotja UsuariFragment (crear/editar usuari) amb el seu propi UsuarisViewModel. */
class UsuariActivity : AppCompatActivity() {

    val viewModel: UsuarisViewModel by viewModels()

    /** Null si s'està creant un usuari nou; en cas contrari, l'ID de l'usuari que s'edita. */
    val usuariId: Int?
        get() = intent.getIntExtra(EXTRA_ID, SENSE_ID).takeIf { it != SENSE_ID }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, UsuariFragment())
            }
        }
    }

    fun tornarEnrere() = finish()

    fun onCreateQuestionnaire() {
        startActivity(FormulariQuestionariActivity.nou(this))
    }

    companion object {
        private const val EXTRA_ID = "id_usuari"
        private const val SENSE_ID = -1

        fun nou(context: Context) = Intent(context, UsuariActivity::class.java)

        fun editar(context: Context, id: Int) =
            Intent(context, UsuariActivity::class.java).putExtra(EXTRA_ID, id)
    }
}
