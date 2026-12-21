package com.example.myapplication.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.example.myapplication.R
import com.example.myapplication.fragments.QuestionariFragment
import com.example.myapplication.viewmodel.QuestionarisViewModel

/** ACTIVITY: allotja QuestionariFragment (detall) amb el seu propi QuestionarisViewModel. */
class QuestionariActivity : AppCompatActivity() {

    val viewModel: QuestionarisViewModel by viewModels()

    val questionariId: Int
        get() = intent.getIntExtra(EXTRA_ID, SENSE_ID)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainerView, QuestionariFragment())
            }
        }
    }

    fun tornarEnrere() = finish()

    fun onEditQuestionnaire(id: Int) {
        startActivity(FormulariQuestionariActivity.editar(this, id))
    }

    companion object {
        private const val EXTRA_ID = "id_questionari"
        private const val SENSE_ID = -1

        fun detall(context: Context, id: Int) =
            Intent(context, QuestionariActivity::class.java).putExtra(EXTRA_ID, id)
    }
}
