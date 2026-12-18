package com.example.myapplication // Sitúa esta clase en el paquete principal, donde se encuentran el modelo Usuario y los recursos.

import android.view.View // Proporciona el tipo de la vista que representa una fila.
import android.widget.ImageButton // Permite acceder al botón gráfico para borrar un usuario.
import android.widget.TextView // Permite acceder a los textos del nombre y los detalles.
import androidx.core.view.ViewCompat // Ofrece métodos compatibles para configurar acciones de accesibilidad.
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat // Proporciona acciones estándar para que TalkBack interactúe con la fila.
import androidx.recyclerview.widget.RecyclerView // Proporciona la clase base ViewHolder utilizada por RecyclerView.

class UsuarisViewHolder(vista: View) : RecyclerView.ViewHolder(vista) { // Recibe la vista de una fila y la entrega al ViewHolder base.

    private val txtTitol: TextView = vista.findViewById(R.id.txtTitol) // Busca y guarda la vista que mostrará el nombre del usuario.
    private val txtDetall: TextView = vista.findViewById(R.id.txtDetall) // Busca y guarda la vista que mostrará los detalles del usuario.
    private val btnEsborrar: ImageButton = vista.findViewById(R.id.btnEsborrar) // Busca y guarda el botón que inicia el borrado.

    fun pinta(usuari: Usuari, alModificar: (Usuari) -> Unit, alEsborrar: (Usuari) -> Unit) { // Enlaza un usuario con esta fila y configura sus acciones.
        val context = itemView.context // Obtiene el contexto de la fila para acceder a recursos y cadenas localizadas.
        txtTitol.text = usuari.nom // Muestra el nombre del usuario como título de la fila.
        txtDetall.text = context.getString( // Formatea el texto de detalles con el recurso localizado correspondiente.
            R.string.detall_usuari, usuari.estudis, usuari.ambit.nom, usuari.edat // Inserta estudios, ámbito y edad en los marcadores de la cadena.
        ) // Finaliza la asignación del texto de detalles.

        itemView.contentDescription = context.getString( // Define lo que TalkBack anunciará al enfocar la fila completa.
            R.string.accessibility_usuari_item, // Selecciona la plantilla accesible que combina nombre y resumen.
            usuari.nom, // Inserta el nombre del usuario en la descripción.
            txtDetall.text // Inserta los detalles que ya se han formateado.
        ) // Finaliza la descripción accesible de la fila.

        // La descripción del botón de papelera identifica a qué usuario se aplicará el borrado.
        btnEsborrar.contentDescription = context.getString(R.string.desc_esborrar_nom, usuari.nom) // Genera una etiqueta como «Esborrar Ana».

        // Reemplaza el nombre predeterminado de la acción de pulsar para describir la edición.
        ViewCompat.replaceAccessibilityAction( // Actualiza una acción accesible de la fila de forma compatible entre versiones de Android.
            itemView, // Aplica la acción al elemento completo de la fila.
            AccessibilityActionCompat.ACTION_CLICK, // Identifica la acción estándar que se ejecuta al activar o pulsar la fila.
            context.getString(R.string.accio_editar), // Proporciona el texto que TalkBack anunciará para esa acción.
            null // No hace falta un callback aquí porque el listener de clic ya implementa la edición.
        ) // Finaliza la configuración accesible de la acción de edición.
        ViewCompat.replaceAccessibilityAction( // Añade una acción accesible para borrar desde el menú de acciones de TalkBack.
            itemView, // Aplica la acción a la fila del usuario.
            AccessibilityActionCompat.ACTION_DISMISS, // Usa la acción estándar de descartar o eliminar un elemento.
            context.getString(R.string.accio_esborrar_usuari, usuari.nom) // Indica en voz alta qué usuario se borraría.
        ) { _, _ -> // Define lo que sucede al ejecutar la acción accesible; los parámetros no se necesitan.
            alEsborrar(usuari) // Llama al callback que normalmente presenta el diálogo de confirmación.
            true // Indica al sistema de accesibilidad que la acción se gestionó.
        } // Finaliza el callback de la acción accesible de borrado.

        itemView.setOnClickListener { alModificar(usuari) } // Al pulsar la fila, ejecuta la acción recibida para modificar el usuario.
        btnEsborrar.setOnClickListener { alEsborrar(usuari) } // Al pulsar la papelera, ejecuta la acción recibida para borrarlo.
    } // Finaliza la configuración visual y funcional de la fila.
} // Finaliza la declaración de UsuarisViewHolder.
