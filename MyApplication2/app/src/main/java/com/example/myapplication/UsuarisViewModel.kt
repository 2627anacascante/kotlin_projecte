package com.example.myapplication

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class UsuarisViewModel : ViewModel() {

    enum class AccioUsuari { AFEGIT, MODIFICAT, ELIMINAT, NONE }

    data class ErrorsUsuari(
        val nom: Int? = null,
        val edat: Int? = null,
        val estudis: Int? = null,
        val ambit: Int? = null
    )

    sealed class EstatFormulari {
        object Idle : EstatFormulari()
        object Desat : EstatFormulari()
        data class Error(val errors: ErrorsUsuari) : EstatFormulari()
    }

    // --- Llista i filtre ---
    private val _filtre = MutableLiveData(FiltreUsuaris())
    val filtre: LiveData<FiltreUsuaris> = _filtre

    private val _usuaris = MutableLiveData<List<Usuari>>()
    val usuaris: LiveData<List<Usuari>> = _usuaris

    private val _total = MutableLiveData(0)
    val total: LiveData<Int> = _total

    // --- Events i estats ---
    private val _accioEvent = MutableLiveData(AccioUsuari.NONE)
    val accioEvent: LiveData<AccioUsuari> = _accioEvent

    private val _estatFormulari = MutableLiveData<EstatFormulari>(EstatFormulari.Idle)
    val estatFormulari: LiveData<EstatFormulari> = _estatFormulari

    private val _usuariEnEdicio = MutableLiveData<Usuari?>(null)
    val usuariEnEdicio: LiveData<Usuari?> = _usuariEnEdicio

    init {
        actualitzaLlista()
    }

    /** L'ÚNIC lloc on es calcula la llista visible: sempre a partir de la COMPLETA. */
    private fun actualitzaLlista() {
        val filtreActual = _filtre.value ?: FiltreUsuaris()
        val tots = RepositoriUsuaris.tots()
        _total.value = tots.size
        _usuaris.value = tots.filter { filtreActual.compleix(it) }
    }

    fun aplicarFiltre(nouFiltre: FiltreUsuaris) {
        _filtre.value = nouFiltre
        actualitzaLlista()
    }

    /** Només canvia el text (el crida el SearchView a cada lletra). */
    fun canviaText(text: String) {
        val actual = _filtre.value ?: FiltreUsuaris()
        if (actual.text != text) aplicarFiltre(actual.copy(text = text))
    }

    fun netejarFiltre() {
        aplicarFiltre(FiltreUsuaris())
    }

    fun eliminar(usuari: Usuari) {
        RepositoriUsuaris.eliminar(usuari.id)
        actualitzaLlista()
        _accioEvent.value = AccioUsuari.ELIMINAT
    }

    /** id = null per a un usuari nou, o l'id del que s'edita. */
    fun preparaFormulari(id: Int?) {
        _usuariEnEdicio.value = id?.let { RepositoriUsuaris.getUsuariById(it) }
        _estatFormulari.value = EstatFormulari.Idle
    }

    fun guardar(nom: String, edatText: String, estudis: String, ambit: Ambit?) {
        val edat = edatText.toIntOrNull()

        val errors = ErrorsUsuari(
            nom = if (nom.esNomValid()) null else R.string.error_nom,
            edat = if (edat != null && edat in FiltreUsuaris.EDAT_MIN..FiltreUsuaris.EDAT_MAX) null
            else R.string.error_edat,
            estudis = if (estudis.isNotBlank()) null else R.string.error_obligatori,
            ambit = if (ambit != null) null else R.string.error_ambit
        )

        if (errors != ErrorsUsuari() || edat == null || ambit == null) {
            _estatFormulari.value = EstatFormulari.Error(errors)
            return
        }

        val original = _usuariEnEdicio.value
        if (original == null) {
            RepositoriUsuaris.afegir(Usuari(RepositoriUsuaris.getNextId(), nom, estudis, ambit, edat))
            _accioEvent.value = AccioUsuari.AFEGIT
        } else {
            RepositoriUsuaris.modificar(
                original.copy(nom = nom, estudis = estudis, ambit = ambit, edat = edat)
            )
            _accioEvent.value = AccioUsuari.MODIFICAT
        }
        actualitzaLlista()
        _estatFormulari.value = EstatFormulari.Desat
    }

    // Un LiveData torna a enviar l'últim valor: un cop tractats, els reiniciem.
    fun resetEvent() {
        _accioEvent.value = AccioUsuari.NONE
    }

    fun resetEstat() {
        _estatFormulari.value = EstatFormulari.Idle
    }
}
