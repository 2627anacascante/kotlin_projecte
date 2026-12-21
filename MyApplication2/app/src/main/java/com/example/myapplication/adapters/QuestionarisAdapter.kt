package com.example.myapplication.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.Questionari
import com.example.myapplication.adapters.QuestionarisViewHolder
import com.example.myapplication.R

/** Adapta la lista de cuestionarios a las filas visuales que muestra RecyclerView. */
class QuestionarisAdapter( // Declara el adaptador que conecta los datos con las filas.
    private var questionaris: List<Questionari>, // Recibe y guarda la lista inicial de cuestionarios que debe mostrar.
    private val alEditar: (Questionari) -> Unit, // Recibe la acción que se ejecuta al seleccionar un cuestionario.
    private val alEsborrar: (Questionari) -> Unit // Recibe la acción que se ejecuta al solicitar borrar un cuestionario.
) : RecyclerView.Adapter<QuestionarisViewHolder>() { // Define que cada elemento visible se gestiona con QuestionarisViewHolder.

    fun update(questionaris: List<Questionari>) { // Sustituye la lista visible por los cuestionarios recibidos.
        this.questionaris = questionaris // Reemplaza la lista actual por la nueva lista de cuestionarios.
        notifyDataSetChanged() // Avisa a RecyclerView para volver a dibujar los elementos actualizados.
    } // Finaliza la actualización de la lista.

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionarisViewHolder { // Crea un contenedor para una fila cuando RecyclerView lo necesita.
        val vista = LayoutInflater.from(parent.context) // Obtiene un inflador usando el contexto visual del contenedor.
            .inflate(R.layout.item_questionari, parent, false) // Convierte el XML de una fila en una vista sin insertarla aún.
        return QuestionarisViewHolder(vista) // Envuelve la vista creada en su ViewHolder correspondiente.
    } // Finaliza la creación del contenedor de fila.

    override fun onBindViewHolder(holder: QuestionarisViewHolder, position: Int) { // Vincula los datos de una posición a una fila reutilizada.
        holder.pinta(questionaris[position], alEditar, alEsborrar) // Pide al ViewHolder mostrar el cuestionario y conectar sus acciones.
    } // Finaliza la vinculación de datos con la fila.

    override fun getItemCount(): Int = questionaris.size // Informa a RecyclerView de cuántos cuestionarios debe mostrar.
} // Finaliza la declaración de QuestionarisAdapter.