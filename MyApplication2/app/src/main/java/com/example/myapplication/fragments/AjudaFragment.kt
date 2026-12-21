package com.example.myapplication.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.google.android.material.appbar.MaterialToolbar

class AjudaFragment : Fragment(R.layout.fragment_ajuda) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // La fletxa ← de la barra superior torna a la pantalla anterior.
        view.findViewById<MaterialToolbar>(R.id.barra).setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Substitueix el fragment actual pel nou i el guarda a la pila (backstack).
        view.findViewById<Button>(R.id.btnVeureAjuda).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, AjudaInicialFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
