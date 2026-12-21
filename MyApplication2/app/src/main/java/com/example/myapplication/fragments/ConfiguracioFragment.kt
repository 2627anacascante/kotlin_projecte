package com.example.myapplication.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.google.android.material.appbar.MaterialToolbar

class ConfiguracioFragment : Fragment(R.layout.fragment_configuracio) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<MaterialToolbar>(R.id.barra).setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
        // Guardar les preferències es farà en una activitat posterior
    }
}
