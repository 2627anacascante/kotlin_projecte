package com.example.myapplication.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.activities.MenuActivity
import com.google.android.material.appbar.MaterialToolbar

class MenuFragment : Fragment(R.layout.fragment_menu) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<MaterialToolbar>(R.id.barra).setNavigationOnClickListener {
            (requireActivity() as MenuActivity).tornarEnrere()
        }
        view.findViewById<Button>(R.id.btnConfiguracio).setOnClickListener {
            (requireActivity() as MenuActivity).onOpenSettings()
        }
        view.findViewById<Button>(R.id.btnDades).setOnClickListener {
            (requireActivity() as MenuActivity).onOpenPersonalData()
        }
        view.findViewById<Button>(R.id.btnAjuda).setOnClickListener {
            (requireActivity() as MenuActivity).onOpenHelp()
        }
        view.findViewById<Button>(R.id.btnTancarSessio).setOnClickListener {
            (requireActivity() as MenuActivity).onLogout()
        }
    }
}
