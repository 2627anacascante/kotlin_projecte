package com.example.myapplication.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.FormulariQuestionariFragment
import com.example.myapplication.viewmodel.QuestionarisViewModel

/** ACTIVITY: allotja FormulariQuestionariFragment (crear/editar) amb el seu propi QuestionarisViewModel. */
class FormulariQuestionariActivity : AppCompatActivity() {

    val viewModel: QuestionarisViewModel by viewModels()

    /** Null si es crea un cuestionari nou; en cas contrari, l'ID del que s'edita. */
    val questionariId: Int?
        get() = intent.getIntExtra(EXTRA_ID, SENSE_ID).takeIf { it != SENSE_ID }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, FormulariQuestionariFragment())
            }
        }
    }

    fun tornarEnrere() = finish()

    companion object {
        private const val EXTRA_ID = "id_questionari"
        private const val SENSE_ID = -1

        fun nou(context: Context) = Intent(context, FormulariQuestionariActivity::class.java)

        fun editar(context: Context, id: Int) =
            Intent(context, FormulariQuestionariActivity::class.java).putExtra(EXTRA_ID, id)
    }
}
