package com.example.myapplication

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class UsuarisAdapter(
    private var usuaris: List<Usuari>,
    private val alModificar: (Usuari) -> Unit,
    private val alEsborrar: (Usuari) -> Unit
) : RecyclerView.Adapter<UsuariHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuariHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usuari, parent, false)
        return UsuariHolder(vista)
    }

    override fun onBindViewHolder(holder: UsuariHolder, position: Int) {
        holder.pinta(usuaris[position], alModificar, alEsborrar)
    }

    override fun getItemCount(): Int = usuaris.size

    /** Substituïm TOTA la llista (filtre o canvi): notifyDataSetChanged té sentit aquí. */
    @SuppressLint("NotifyDataSetChanged")
    fun updateList(novaLlista: List<Usuari>) {
        usuaris = novaLlista
        notifyDataSetChanged()
    }

    /** L'usuari que hi ha ara a una posició (el fa servir el swipe). */
    fun usuariA(posicio: Int): Usuari = usuaris[posicio]
}
