package com.example.myapplication.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.activities.LogoActivity

class LogoFragment : Fragment(R.layout.fragment_logo) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.setOnClickListener {
            (requireActivity() as LogoActivity).onEnter()
        }
    }
}
