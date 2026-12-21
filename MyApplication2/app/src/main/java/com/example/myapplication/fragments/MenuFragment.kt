package com.example.myapplication.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.myapplication.R
import com.google.android.material.appbar.MaterialToolbar

class MenuFragment : Fragment(R.layout.fragment_menu) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<MaterialToolbar>(R.id.barra).setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<Button>(R.id.btnConfiguracio).setOnClickListener {
            navegarA(ConfiguracioFragment())
        }
        view.findViewById<Button>(R.id.btnDades).setOnClickListener {
            navegarA(DadesPersonalsFragment())
        }
        view.findViewById<Button>(R.id.btnAjuda).setOnClickListener {
            navegarA(AjudaFragment())
        }
        view.findViewById<Button>(R.id.btnTancarSessio).setOnClickListener {
            // Destí de primer nivell: buida la pila i carrega el fragment (sense tornar enrere).
            parentFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
            parentFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainerView, LoginFragment())
                .commit()
        }
    }

    // Substitueix el fragment actual pel nou i el guarda a la pila (backstack).
    private fun navegarA(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.fragmentContainerView, fragment)
            .addToBackStack(null)
            .commit()
    }
}
