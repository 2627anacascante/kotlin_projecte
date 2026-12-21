package com.example.myapplication.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.activities.AjudaActivity
import com.google.android.material.appbar.MaterialToolbar

class AjudaFragment : Fragment(R.layout.fragment_ajuda) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // La fletxa ← de la barra superior torna a la pantalla anterior.
        view.findViewById<MaterialToolbar>(R.id.barra).setNavigationOnClickListener {
            (requireActivity() as AjudaActivity).tornarEnrere()
        }

        view.findViewById<Button>(R.id.btnVeureAjuda).setOnClickListener {
            (requireActivity() as AjudaActivity).onShowHelp()
        }
    }
}
