package com.example.myapplication.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.activities.AjudaInicialActivity

class AjudaInicialFragment : Fragment(R.layout.fragment_ajuda_inicial) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.btnEntesos).setOnClickListener {
            (requireActivity() as AjudaInicialActivity).onContinue()
        }
    }
}
