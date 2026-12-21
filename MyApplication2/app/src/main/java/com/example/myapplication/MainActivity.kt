package com.example.myapplication // Define el paquete principal de la aplicación.

import android.os.Bundle // Proporciona el estado guardado que Android entrega al crear la actividad.
import android.view.View // Permite cambiar la visibilidad de las listas y del contenedor de fragmentos.
import android.widget.Toast // Permite mostrar mensajes breves en pantalla.
import androidx.activity.enableEdgeToEdge // Habilita que la interfaz pueda dibujarse detrás de las barras del sistema.
import androidx.activity.viewModels // Proporciona el delegado para obtener un ViewModel asociado a la actividad.
import androidx.appcompat.app.AppCompatActivity // Clase base de AndroidX para crear una actividad compatible.
import androidx.core.view.ViewCompat // Ofrece utilidades compatibles para configurar vistas.
import androidx.core.view.WindowInsetsCompat // Permite consultar el espacio ocupado por las barras del sistema.
import androidx.recyclerview.widget.RecyclerView // Vista optimizada para mostrar listas.
import com.google.android.material.dialog.MaterialAlertDialogBuilder // Construye diálogos Material de confirmación.
import com.example.myapplication.viewmodel.QuestionarisViewModel // Gestiona la carga remota de cuestionarios y sus operaciones locales.

class MainActivity : AppCompatActivity() { // Declara la actividad principal de la aplicación.

    private val usuarisViewModel: UsuarisViewModel by viewModels() // Obtiene el ViewModel de usuarios asociado a esta actividad.
    private val questionarisViewModel: QuestionarisViewModel by viewModels() // Obtiene el ViewModel de cuestionarios asociado a esta actividad.
    private lateinit var adapter: UsuarisAdapter // Guarda el adaptador de la lista de usuarios.
    private lateinit var questionariAdapter: QuestionarisAdapter // Guarda el adaptador de la lista de cuestionarios.
    private lateinit var contenidorLlistes: View // Referencia al panel que contiene las dos listas.
    private lateinit var contenidorFragments: View // Referencia al área donde se abren los formularios.

    override fun onCreate(savedInstanceState: Bundle?) { // Se ejecuta cuando Android crea la actividad.
        super.onCreate(savedInstanceState) // Ejecuta la inicialización de la clase base.
        enableEdgeToEdge() // Permite que la ventana use toda la pantalla, incluidas las áreas bajo las barras del sistema.
        setContentView(R.layout.activity_main) // Carga el diseño XML de la actividad.

        contenidorLlistes = findViewById(R.id.llistaContenidor) // Busca el panel de las listas y sus acciones.
        contenidorFragments = findViewById(R.id.fragmentContainerView) // Busca el contenedor destinado a los formularios.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Configura cómo se aplican los espacios de las barras del sistema a la vista principal.
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene los tamaños de las barras superior, inferior y laterales.
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Añade espacio interior para evitar que el contenido quede tapado por las barras.
            insets // Devuelve los insets para que puedan seguir propagándose a otras vistas.
        } // Finaliza el listener de insets.

        supportFragmentManager.addOnBackStackChangedListener { // Mantiene visibles las listas o el formulario según la navegación.
            val formulariObert = supportFragmentManager.backStackEntryCount > 0 // Comprueba si hay un formulario abierto sobre el panel.
            contenidorLlistes.visibility = if (formulariObert) View.GONE else View.VISIBLE // Oculta las listas mientras se muestra un formulario.
            contenidorFragments.visibility = if (formulariObert) View.VISIBLE else View.GONE // Muestra el formulario solo durante la navegación.
        } // Finaliza el listener de navegación.

        //al viewholder
        val rV = findViewById<RecyclerView>(R.id.rUView) // Busca en el diseño la lista RecyclerView.

        val listUsuaris = usuarisViewModel.usuaris.value.orEmpty() // Obtiene los usuarios remotos disponibles o una lista vacía mientras cargan.
        adapter = UsuarisAdapter( // Crea el adaptador que convierte los usuarios en elementos visuales de la lista.
            listUsuaris, // Proporciona al adaptador los usuarios disponibles inicialmente.
            alModificar = { obrirFormulari(UsuariFragment.editar(it.id)) }, // Abre el formulario de edición del usuario seleccionado.
            alEsborrar = ::confirmarEsborratUsuari // Solicita confirmación antes de borrar un usuario.
        ) // Finaliza la creación del adaptador.
        rV.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this) // Organiza los elementos de la lista en una columna vertical.
        rV.adapter = adapter // Asocia el adaptador para que RecyclerView muestre los usuarios.

        //al viewmodel
        usuarisViewModel.usuaris.observe(this) { usuaris -> // Observa los cambios de la lista remota de usuarios.
            adapter.updateList(usuaris) // Actualiza los elementos que muestra el adaptador con la lista recibida.
        } // Finaliza la observación de usuarios.
        usuarisViewModel.error.observe(this) { msg -> // Observa los errores de descarga de usuarios.
            msg?.let { // Continúa únicamente si hay un mensaje de error.
                Toast.makeText(this, it, Toast.LENGTH_LONG).show() // Muestra el error en un mensaje temporal de larga duración.
            } // Finaliza la comprobación del mensaje.
        } // Finaliza la observación de errores.
        findViewById<View>(R.id.btnAfegirUsuari).setOnClickListener { // Configura la acción del botón de alta de usuarios.
            obrirFormulari(UsuariFragment.nou()) // Abre el formulario de creación de usuarios.
        } // Finaliza la acción de alta de usuarios.

        //al viewholder
        val rVQuestionaris = findViewById<RecyclerView>(R.id.rQView) // Busca en el diseño la lista RecyclerView de cuestionarios.
        val listQuestionaris = questionarisViewModel.questionaris.value.orEmpty() // Obtiene los cuestionarios actuales o una lista vacía mientras cargan.
        questionariAdapter = QuestionarisAdapter( // Crea el adaptador que muestra los cuestionarios.
            listQuestionaris, // Pasa los elementos disponibles inicialmente.
            alEditar = { obrirFormulari(FormulariQuestionariFragment.editar(it.id)) }, // Abre el formulario de edición del elemento seleccionado.
            alEsborrar = ::confirmarEsborratQuestionari // Solicita confirmación antes de borrar un cuestionario.
        ) // Finaliza la creación del adaptador.
        rVQuestionaris.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this) // Organiza los cuestionarios en una columna vertical.
        rVQuestionaris.adapter = questionariAdapter // Asocia el adaptador a la lista de cuestionarios.

        //al viewmodel
        questionarisViewModel.questionaris.observe(this) { questionaris -> // Observa los cambios de la lista de cuestionarios.
            questionariAdapter.update(questionaris) // Actualiza las filas del adaptador con la lista publicada.
        } // Finaliza la observación de cuestionarios.
        questionarisViewModel.error.observe(this) { msg -> // Observa los errores de descarga o modificación de cuestionarios.
            msg?.let { // Continúa solo cuando hay un error que mostrar.
                Toast.makeText(this, it, Toast.LENGTH_LONG).show() // Informa del error mediante un mensaje temporal.
            } // Finaliza la comprobación del mensaje.
        } // Finaliza la observación de errores.
        findViewById<View>(R.id.btnAfegirQuestionari).setOnClickListener { // Configura la acción del botón de alta de cuestionarios.
            obrirFormulari(FormulariQuestionariFragment.nou()) // Abre el formulario de creación de cuestionarios.
        } // Finaliza la acción de alta de cuestionarios.
    } // Finaliza la inicialización de la actividad.

    private fun obrirFormulari(fragment: androidx.fragment.app.Fragment) { // Muestra un formulario dentro del contenedor de fragmentos.
        contenidorLlistes.visibility = View.GONE // Oculta las dos listas para dejar libre la pantalla.
        contenidorFragments.visibility = View.VISIBLE // Hace visible el contenedor del formulario.
        supportFragmentManager.beginTransaction() // Inicia la transacción de navegación.
            .replace(R.id.fragmentContainerView, fragment) // Reemplaza el fragmento activo por el formulario solicitado.
            .addToBackStack(null) // Guarda la pantalla anterior para poder volver a las listas.
            .commit() // Aplica la navegación.
    } // Finaliza la apertura del formulario.

    private fun confirmarEsborratUsuari(usuari: Usuari) { // Pide confirmación antes de borrar el usuario seleccionado.
        MaterialAlertDialogBuilder(this) // Construye el diálogo con el estilo Material de la aplicación.
            .setTitle(R.string.dialeg_titol) // Indica que se va a borrar un usuario.
            .setMessage(R.string.dialeg_missatge) // Avisa de que el borrado no se puede deshacer.
            .setNegativeButton(R.string.cancellar, null) // Permite cancelar sin cambiar los datos.
            .setPositiveButton(R.string.esborrar) { _, _ -> // Procesa la confirmación del borrado.
                usuarisViewModel.eliminar(usuari, FiltreUsuaris()) // Solicita al ViewModel eliminar el elemento en el servidor.
            } // Finaliza la acción positiva.
            .show() // Presenta el diálogo.
    } // Finaliza la confirmación de borrado del usuario.

    private fun confirmarEsborratQuestionari(questionari: Questionari) { // Pide confirmación antes de borrar el cuestionario seleccionado.
        MaterialAlertDialogBuilder(this) // Construye el diálogo de confirmación.
            .setTitle(R.string.dialeg_titol_questionari) // Indica que se va a borrar un cuestionario.
            .setMessage(R.string.dialeg_missatge) // Avisa de que el borrado no se puede deshacer.
            .setNegativeButton(R.string.cancellar, null) // Permite cancelar sin cambiar los datos.
            .setPositiveButton(R.string.esborrar) { _, _ -> // Procesa la confirmación del borrado.
                questionarisViewModel.eliminar(questionari) // Solicita al ViewModel eliminar el elemento en el servidor.
            } // Finaliza la acción positiva.
            .show() // Presenta el diálogo.
    } // Finaliza la confirmación de borrado del cuestionario.
} // Finaliza la clase MainActivity.