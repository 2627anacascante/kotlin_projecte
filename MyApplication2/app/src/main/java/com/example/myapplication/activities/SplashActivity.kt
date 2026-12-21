package com.example.myapplication.activities

import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.MainActivity
import com.example.myapplication.R

/**
 * Pantalla de benvinguda (splash). És l'Activity d'inici de l'app (LAUNCHER).
 * Anima el logotip (fade + escala amb rebot), després el nom i l'eslogan,
 * i en acabar obre MainActivity (pantalla de login) i es tanca per no tornar-hi amb Enrere.
 */
class SplashActivity : AppCompatActivity() { // Declara la actividad de bienvenida.

    override fun onCreate(savedInstanceState: Bundle?) { // Android llama a este método al crear la actividad.
        super.onCreate(savedInstanceState) // Ejecuta la inicialización de la actividad base.
        setContentView(R.layout.activity_splash) // Infla y muestra el layout de la pantalla de bienvenida.

        val logo = findViewById<ImageView>(R.id.imgLogo) // Busca la imagen del logotipo dentro del layout.
        val nom = findViewById<TextView>(R.id.txtNomApp) // Busca el texto del nombre de la aplicación.
        val eslogan = findViewById<TextView>(R.id.txtEslogan) // Busca el texto del eslogan.

        // Estat inicial de l'animació
        logo.alpha = 0f // Hace que el logotipo empiece completamente transparente.
        logo.scaleX = 0.3f // Hace que el logotipo empiece reducido horizontalmente.
        logo.scaleY = 0.3f // Hace que el logotipo empiece reducido verticalmente.
        nom.alpha = 0f // Oculta inicialmente el nombre de la aplicación.
        eslogan.alpha = 0f // Oculta inicialmente el eslogan.

        // 1) Logo: apareix i creix amb efecte de rebot
        logo.animate() // Obtiene el animador asociado a la vista del logotipo.
            .alpha(1f).scaleX(1f).scaleY(1f) // Lo vuelve opaco y lo lleva a su tamaño normal en ambos ejes.
            .setDuration(900) // Hace que la animación dure 900 milisegundos.
            .setInterpolator(OvershootInterpolator()) // Sobrepasa ligeramente el tamaño final y luego vuelve a él.
            .start() // Inicia la animación configurada.

        // 2) Nom de l'app, amb retard
        nom.animate().alpha(1f).setStartDelay(700).setDuration(500).start() // Hace aparecer el nombre tras 700 ms y durante 500 ms.

        // 3) Eslogan; quan acaba, esperem un moment i obrim l'app
        eslogan.animate() // Obtiene el animador asociado a la vista del eslogan.
            .alpha(1f).setStartDelay(1100).setDuration(500) // Lo muestra tras 1100 ms y anima la opacidad durante 500 ms.
            .withEndAction { eslogan.postDelayed({ obrirApp() }, 800) } // Al terminar, espera 800 ms antes de abrir la aplicación.
            .start() // Inicia la animación del eslogan.
    } // Finaliza la configuración inicial del splash.

    private fun obrirApp() { // Abre la actividad principal si el splash sigue activo.
        if (isFinishing) return // Evita navegar si la actividad ya se está cerrando.
        startActivity(Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_SKIP_SPLASH, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        })
        finish() // Cierra el splash para que Atrás no vuelva a mostrarlo.
    } // Finaliza la navegación a la aplicación principal.
} // Finaliza la declaración de SplashActivity.