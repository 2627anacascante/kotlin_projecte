package com.example.myapplication // Sitúa este fragmento en el paquete principal de la aplicación.

import android.os.Bundle // Permite leer el estado guardado al recrear la pantalla.
import android.view.View // Proporciona el tipo de la vista raíz que recibe el fragmento.
import android.widget.Button // Permite acceder a los botones Aplicar y Limpiar.
import android.widget.TextView // Permite mostrar el rango de edad elegido.
import androidx.fragment.app.Fragment // Proporciona la clase base para crear una pantalla con fragmentos.
import androidx.fragment.app.activityViewModels // Comparte el ViewModel con los demás fragmentos de la actividad.
import com.example.myapplication.viewmodel.FiltreViewModel // Importa la lógica y el estado del filtro.
import com.google.android.material.chip.ChipGroup // Permite leer y modificar el ámbito seleccionado.
import com.google.android.material.slider.RangeSlider // Permite seleccionar las edades mínima y máxima.
import com.google.android.material.textfield.TextInputLayout // Permite leer el texto del campo de nombre.

class FiltreFragment : Fragment(R.layout.fragment_filtre) { // Declara la pantalla de filtros y su layout.

    private val viewModel: FiltreViewModel by activityViewModels() // Obtiene el ViewModel compartido durante la vida de la actividad.

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) { // Se ejecuta cuando el layout ya está creado.
        super.onViewCreated(view, savedInstanceState) // Deja que Fragment complete su inicialización normal.

        val tilNom = view.findViewById<TextInputLayout>(R.id.tilNomFiltre) // Busca el campo donde se filtra por nombre.
        val sliderEdat = view.findViewById<RangeSlider>(R.id.sliderEdat) // Busca el selector del rango de edades.
        val txtRang = view.findViewById<TextView>(R.id.txtRangEdat) // Busca el texto que resume las edades seleccionadas.
        val chipsAmbit = view.findViewById<ChipGroup>(R.id.chipsAmbit) // Busca el grupo de opciones de ámbito.

        // La primera vez muestra el filtro guardado; al recrear la pantalla conserva el estado visual restaurado por Android.
        if (savedInstanceState == null) { // Comprueba que no se está reconstruyendo la pantalla tras una rotación u otro cambio.
            mostraFiltre(viewModel.filtre.value ?: FiltreUsuaris(), tilNom, sliderEdat, chipsAmbit) // Carga el filtro actual o los valores predeterminados.
        } // Termina la inicialización condicional del filtro visual.

        mostraRang(sliderEdat, txtRang) // Enseña inmediatamente los límites actuales del selector.
        sliderEdat.addOnChangeListener { slider, _, _ -> mostraRang(slider, txtRang) } // Actualiza el texto cada vez que cambia cualquier extremo del rango.

        view.findViewById<Button>(R.id.btnAplicar).setOnClickListener { // Ejecuta el bloque cuando se pulsa Aplicar.
            val (min, max) = sliderEdat.values.map { it.toInt() } // Convierte los dos valores del selector a edades enteras.
            viewModel.aplicarFiltre( // Guarda el filtro completo en el ViewModel.
                FiltreUsuaris( // Construye un filtro con los criterios elegidos en pantalla.
                    text = tilNom.textEscrit().trim(), // Lee el nombre y elimina espacios sobrantes al principio y al final.
                    edatMin = min, // Establece la edad mínima seleccionada.
                    edatMax = max, // Establece la edad máxima seleccionada.
                    ambit = chipsAmbit.ambitMarcat() // Obtiene el ámbito elegido, o null si no se seleccionó ninguno.
                ) // Finaliza la construcción del filtro.
            ) // Finaliza la llamada que aplica el filtro.
            navegarAPrincipal(UsuarisFragment()) // Vuelve a la lista de usuarios, que observa el filtro compartido.
        } // Finaliza el manejador del botón Aplicar.
        view.findViewById<Button>(R.id.btnNetejar).setOnClickListener { // Ejecuta el bloque cuando se pulsa Limpiar.
            viewModel.netejarFiltre() // Restablece en el ViewModel todos los criterios a sus valores predeterminados.
            mostraFiltre(FiltreUsuaris(), tilNom, sliderEdat, chipsAmbit) // Refleja esos valores predeterminados en los controles de esta pantalla.
        } // Finaliza el manejador del botón Limpiar.

        configurarBarraInferior(view, R.id.nav_filtre) // Configura la navegación inferior y marca como seleccionada la sección de filtros.
    } // Finaliza la inicialización de la vista.

    private fun mostraFiltre( // Declara un método privado que coloca un filtro en los controles.
        filtre: FiltreUsuaris, // Recibe los criterios que deben mostrarse.
        tilNom: TextInputLayout, // Recibe el campo de texto para actualizar el nombre.
        sliderEdat: RangeSlider, // Recibe el selector para actualizar los límites de edad.
        chipsAmbit: ChipGroup // Recibe el grupo para marcar el ámbito seleccionado.
    ) { // Abre el cuerpo del método.
        tilNom.editText?.setText(filtre.text) // Muestra el texto del filtro si el campo editable existe.
        sliderEdat.values = listOf(filtre.edatMin.toFloat(), filtre.edatMax.toFloat()) // Ajusta el selector a la edad mínima y máxima.
        chipsAmbit.marcaAmbit(filtre.ambit) // Marca el ámbito guardado o desmarca todos si es null.
    } // Finaliza el método que actualiza los controles.

    private fun mostraRang(slider: RangeSlider, txtRang: TextView) { // Declara el método que presenta el rango seleccionado como texto.
        val (min, max) = slider.values.map { it.toInt() } // Convierte los valores del selector a números enteros.
        txtRang.text = getString(R.string.rang_edat, min, max) // Formatea y muestra el mensaje localizado con las edades mínima y máxima.
    } // Finaliza el método que actualiza el texto del rango.
} // Finaliza la declaración de FiltreFragment.
