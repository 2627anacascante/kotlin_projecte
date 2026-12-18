package com.example.myapplication // Define el paquete principal de la aplicación.

import android.os.Bundle // Proporciona el estado guardado que Android entrega al crear la actividad.
import android.widget.Toast // Permite mostrar mensajes breves en pantalla.
import androidx.activity.enableEdgeToEdge // Habilita que la interfaz pueda dibujarse detrás de las barras del sistema.
import androidx.activity.viewModels // Proporciona el delegado para obtener un ViewModel asociado a la actividad.
import androidx.appcompat.app.AppCompatActivity // Clase base de AndroidX para crear una actividad compatible.
import androidx.core.view.ViewCompat // Ofrece utilidades compatibles para configurar vistas.
import androidx.core.view.WindowInsetsCompat // Permite consultar el espacio ocupado por las barras del sistema.
import androidx.recyclerview.widget.RecyclerView // Vista optimizada para mostrar listas.
import com.example.myapplication.viewmodel.QuestionarisViewModel // Gestiona la carga remota de cuestionarios y sus operaciones locales.

class MainActivity : AppCompatActivity() { // Declara la actividad principal de la aplicación.

    private val usuarisViewModel: UsuarisViewModel by viewModels() // Obtiene el ViewModel de usuarios asociado a esta actividad.
    private val questionarisViewModel: QuestionarisViewModel by viewModels() // Obtiene el ViewModel de cuestionarios asociado a esta actividad.
    private lateinit var adapter: UsuarisAdapter // Declara el adaptador que se inicializará al configurar la lista.

    private lateinit var questionariAdapter: QuestionarisAdapter

    override fun onCreate(savedInstanceState: Bundle?) { // Se ejecuta cuando Android crea la actividad.
        super.onCreate(savedInstanceState) // Ejecuta la inicialización de la clase base.
        enableEdgeToEdge() // Permite que la ventana use toda la pantalla, incluidas las áreas bajo las barras del sistema.
        setContentView(R.layout.activity_main) // Carga el diseño XML de la actividad.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Configura cómo se aplican los espacios de las barras del sistema a la vista principal.
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene los tamaños de las barras superior, inferior y laterales.
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Añade espacio interior para evitar que el contenido quede tapado por las barras.
            insets // Devuelve los insets para que puedan seguir propagándose a otras vistas.
        } // Finaliza el listener de insets.
        // Añade el fragmento de inicio de sesión solo al crear la actividad por primera vez, no al restaurarla tras un giro.
        if (savedInstanceState == null) { // Comprueba si no existe estado anterior que Android deba restaurar.
            supportFragmentManager.beginTransaction() // Inicia una transacción para modificar los fragmentos de la actividad.
                .add(R.id.fragmentContainerView, LoginFragment()) // Inserta el fragmento de inicio de sesión en el contenedor indicado.
                .commit() // Confirma y aplica la transacción.
        } // Termina la comprobación de la creación inicial.

        val rV = findViewById<RecyclerView>(R.id.rUView) // Busca en el diseño la lista RecyclerView.

        val listUsuaris = usuarisViewModel.usuaris.value.orEmpty() // Obtiene los usuarios remotos disponibles o una lista vacía mientras cargan.
        adapter = UsuarisAdapter( // Crea el adaptador que convierte los usuarios en elementos visuales de la lista.
            listUsuaris, // Proporciona al adaptador los usuarios disponibles inicialmente.
            alModificar = {}, // No ejecuta ninguna acción de modificación desde esta lista.
            alEsborrar = {} // No ejecuta ninguna acción de borrado desde esta lista.
        ) // Finaliza la creación del adaptador.
        rV.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this) // Organiza los elementos de la lista en una columna vertical.
        rV.adapter = adapter // Asocia el adaptador para que RecyclerView muestre los usuarios.

        usuarisViewModel.usuaris.observe(this) { usuaris -> // Observa los cambios de la lista remota de usuarios.
            adapter.updateList(usuaris) // Actualiza los elementos que muestra el adaptador con la lista recibida.
        } // Finaliza la observación de usuarios.
        usuarisViewModel.error.observe(this) { msg -> // Observa los errores de descarga de usuarios.
            msg?.let { // Continúa únicamente si hay un mensaje de error.
                Toast.makeText(this, it, Toast.LENGTH_LONG).show() // Muestra el error en un mensaje temporal de larga duración.
            } // Finaliza la comprobación del mensaje.
        } // Finaliza la observación de errores.
        val rVQuestionaris = findViewById<RecyclerView>(R.id.rQView)
        val listQuestionaris = questionarisViewModel.questionaris.value.orEmpty()
        questionariAdapter = QuestionarisAdapter(
            listQuestionaris, alEditar = {}, alEsborrar = {}
        )
        rVQuestionaris.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        rVQuestionaris.adapter = questionariAdapter

        questionarisViewModel.questionaris.observe(this) { questionaris ->
            questionariAdapter.update(questionaris)
        }
        questionarisViewModel.error.observe(this) { msg ->
            msg?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }
    } // Finaliza la inicialización de la actividad.
} // Finaliza la clase MainActivity.