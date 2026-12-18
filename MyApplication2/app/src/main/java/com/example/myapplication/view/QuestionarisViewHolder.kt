package com.example.myapplication // Sitúa esta clase en el paquete principal, donde están los modelos y recursos.
import android.view.View // Proporciona el tipo de la vista inflada que representa una fila.
import android.widget.ImageButton // Permite acceder al botón gráfico para borrar el cuestionario.
import android.widget.TextView // Permite acceder a los textos del título y el resumen.
import androidx.core.view.ViewCompat // Ofrece operaciones de compatibilidad para gestionar accesibilidad.
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat // Define acciones accesibles personalizadas o estándar para TalkBack.
import androidx.recyclerview.widget.RecyclerView // Proporciona la clase base ViewHolder usada por RecyclerView.

/** Mantiene las referencias a las vistas de una fila de cuestionario y enlaza su contenido y acciones. */
class QuestionarisViewHolder(vista: View) : RecyclerView.ViewHolder(vista) { // Recibe la vista de una fila y la entrega a RecyclerView.ViewHolder.

    private val txtTitol: TextView = vista.findViewById(R.id.txtTitol) // Busca y guarda la vista que muestra el título.
    private val txtDetall: TextView = vista.findViewById(R.id.txtDetall) // Busca y guarda la vista que muestra número de preguntas y ámbito.
    private val btnEsborrar: ImageButton = vista.findViewById(R.id.btnEsborrar) // Busca y guarda el botón para borrar el cuestionario.

    fun pinta( // Enlaza un cuestionario con esta fila y configura las acciones disponibles.
        questionari: Questionari, // Recibe los datos que la fila debe representar.
        alEditar: (Questionari) -> Unit, // Recibe la acción que abre el detalle al pulsar la fila.
        alEsborrar: (Questionari) -> Unit // Recibe la acción que inicia el borrado del cuestionario.
    ) { // Comienza la configuración de los textos, accesibilidad y eventos.
        val context = itemView.context // Obtiene el contexto de la fila para acceder a recursos y cadenas localizadas.
        txtTitol.text = questionari.titol // Muestra el título del cuestionario en la fila.
        txtDetall.text = context.getString( // Formatea el resumen usando la cadena localizada del proyecto.
            R.string.detall_questionari, // Selecciona la plantilla con marcadores para preguntas y ámbito.
            questionari.preguntes, // Proporciona la cantidad de preguntas para el primer marcador.
            questionari.ambit.nom // Proporciona el nombre del ámbito para el segundo marcador.
        ) // Finaliza el formato y asignación del resumen.
        itemView.contentDescription = context.getString( // Define la descripción completa que TalkBack anunciará para la fila.
            R.string.accessibility_questionari_item, // Selecciona la plantilla accesible de título y resumen.
            questionari.titol, // Inserta el título en la descripción accesible.
            txtDetall.text // Inserta el resumen ya formateado en la descripción accesible.
        ) // Finaliza la asignación de la descripción accesible de la fila.
        btnEsborrar.contentDescription = context.getString( // Asigna una descripción específica al botón de borrado.
            R.string.desc_esborrar_questionari_nom, // Selecciona la plantilla que anuncia la acción y el nombre del elemento.
            questionari.titol // Inserta el título para distinguir qué cuestionario se borrará.
        ) // Finaliza la descripción accesible del botón.

        ViewCompat.replaceAccessibilityAction( // Reemplaza la etiqueta accesible predeterminada de la acción de pulsar.
            itemView, // Aplica la acción al elemento completo de la fila.
            AccessibilityActionCompat.ACTION_CLICK, // Identifica la acción estándar que TalkBack ejecuta al activar el elemento.
            context.getString(R.string.accio_veure_questionari, questionari.titol), // Anuncia que la acción abre el detalle de este cuestionario.
            null // No requiere una función adicional porque el listener de clic ya gestiona la acción.
        ) // Finaliza la personalización accesible de la acción de abrir el detalle.
        ViewCompat.replaceAccessibilityAction( // Añade o reemplaza la acción accesible de descartar/eliminar.
            itemView, // Aplica la acción accesible a la fila del cuestionario.
            AccessibilityActionCompat.ACTION_DISMISS, // Utiliza la acción estándar que lectores de pantalla exponen como descartar.
            context.getString(R.string.accio_esborrar_questionari, questionari.titol) // Describe qué cuestionario se borrará al ejecutar esa acción.
        ) { _, _ -> // Define el comportamiento de la acción accesible; los argumentos no son necesarios.
            alEsborrar(questionari) // Invoca el callback que inicia la confirmación de borrado.
            true // Indica que la acción se ha gestionado correctamente.
        } // Finaliza el comportamiento de la acción accesible de borrado.

        // Al pulsar la fila se abre el detalle; desde allí se puede editar el cuestionario.
        itemView.setOnClickListener { alEditar(questionari) } // Asocia el toque de la fila con el callback recibido.
        btnEsborrar.setOnClickListener { alEsborrar(questionari) } // Asocia el toque del botón de papelera con el callback de borrado.
    } // Finaliza la configuración de una fila concreta.
} // Finaliza la declaración de QuestionarisViewHolder.
