package com.example.myapplication

import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import androidx.recyclerview.widget.RecyclerView

class UsuariHolder(vista: View) : RecyclerView.ViewHolder(vista) {

    private val txtTitol: TextView = vista.findViewById(R.id.txtTitol)
    private val txtDetall: TextView = vista.findViewById(R.id.txtDetall)
    private val btnEsborrar: ImageButton = vista.findViewById(R.id.btnEsborrar)

    fun pinta(usuari: Usuari, alModificar: (Usuari) -> Unit, alEsborrar: (Usuari) -> Unit) {
        val context = itemView.context
        txtTitol.text = usuari.nom
        txtDetall.text = context.getString(
            R.string.detall_usuari, usuari.estudis, usuari.ambit.nom, usuari.edat
        )

        // La paperera diu A QUI esborra ("Esborrar Pep")
        btnEsborrar.contentDescription = context.getString(R.string.desc_esborrar_nom, usuari.nom)

        // TalkBack diu "Toca dues vegades per editar"
        ViewCompat.replaceAccessibilityAction(
            itemView,
            AccessibilityActionCompat.ACTION_CLICK,
            context.getString(R.string.accio_editar),
            null
        )

        itemView.setOnClickListener { alModificar(usuari) }
        btnEsborrar.setOnClickListener { alEsborrar(usuari) }
    }
}
