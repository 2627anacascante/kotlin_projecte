package com.example.myapplication // Sitúa el adaptador y el modelo Usuari en el paquete principal.

import android.annotation.SuppressLint // Permite indicar que una advertencia concreta está controlada intencionadamente.
import android.view.LayoutInflater // Permite convertir el XML de una fila en una vista.
import android.view.ViewGroup // Representa el contenedor padre de las filas de RecyclerView.
import androidx.recyclerview.widget.RecyclerView // Proporciona la clase base para enlazar datos con una lista reciclable.

class UsuarisAdapter( // Declara el adaptador que conecta la lista de usuarios con sus filas visuales.
    private var usuaris: List<Usuari>, // Guarda la lista actual de usuarios que debe mostrar RecyclerView.
    private val alModificar: (Usuari) -> Unit, // Recibe la acción que se ejecuta al seleccionar un usuario para editarlo.
    private val alEsborrar: (Usuari) -> Unit // Recibe la acción que se ejecuta al solicitar borrar un usuario.
) : RecyclerView.Adapter<UsuarisViewHolder>() { // Indica que las filas se gestionan mediante UsuarisViewHolder.

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarisViewHolder { // Crea una fila cuando RecyclerView necesita otra vista.
        val vista = LayoutInflater.from(parent.context) // Obtiene el inflador usando el contexto visual del contenedor.
            .inflate(R.layout.item_usuari, parent, false) // Infla el layout de usuario sin añadirlo aún al padre.
        return UsuarisViewHolder(vista) // Envuelve la vista creada en un ViewHolder para reutilizarla.
    } // Finaliza la creación del ViewHolder.

    override fun onBindViewHolder(holder: UsuarisViewHolder, position: Int) { // Asigna a una fila reutilizada los datos de su posición.
        holder.pinta(usuaris[position], alModificar, alEsborrar) // Pide al ViewHolder mostrar el usuario y conectar las dos acciones.
    } // Finaliza el enlace de los datos con la fila.

    override fun getItemCount(): Int = usuaris.size // Informa a RecyclerView de cuántos usuarios hay que mostrar.

    /** Sustituye la lista completa, por ejemplo, cuando se aplica un filtro o cambian los datos. */
    @SuppressLint("NotifyDataSetChanged") // Suprime la advertencia porque se reemplaza deliberadamente la lista entera.
    fun updateList(novaLlista: List<Usuari>) { // Recibe la nueva lista que debe mostrar el adaptador.
        usuaris = novaLlista // Reemplaza la referencia a la lista anterior.
        notifyDataSetChanged() // Solicita a RecyclerView volver a enlazar y dibujar todos los elementos.
    } // Finaliza la sustitución de la lista.

    /** Devuelve el usuario de una posición concreta, usado para identificar la fila al deslizarla. */
    fun usuariA(posicio: Int): Usuari = usuaris[posicio] // Devuelve el elemento que ocupa la posición indicada.
} // Finaliza la declaración de UsuarisAdapter.
