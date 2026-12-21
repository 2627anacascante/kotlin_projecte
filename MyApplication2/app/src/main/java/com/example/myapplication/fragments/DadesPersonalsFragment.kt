package com.example.myapplication.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.activities.DadesPersonalsActivity
import com.google.android.material.appbar.MaterialToolbar

class DadesPersonalsFragment : Fragment(R.layout.fragment_dades_personals) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<MaterialToolbar>(R.id.barra).setNavigationOnClickListener {
            (requireActivity() as DadesPersonalsActivity).tancar()
        }

        view.findViewById<Button>(R.id.btnGuardar).setOnClickListener {
            (requireActivity() as DadesPersonalsActivity).tancar()
        }
    }
}
