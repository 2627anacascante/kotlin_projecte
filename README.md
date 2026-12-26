Video Aplicació, part 8.1 en endevant, a la carpeta drive-> https://drive.google.com/drive/folders/1IVaBAHHqicvgjdy83pdZZnJ3NFWz2jzy?usp=drive_link

Video Aplicació, de la part 05 a la part 06-> link: https://drive.google.com/file/d/1y3pUUMdqpspY5izHf9X5cKEDOb_4YryB/view?usp=sharing

Video Aplicació, part 7.1 i 7.2-> https://drive.google.com/file/d/1c6lZT8F2KN-FuLH9sL74-UuvYf1bVHOP/view?usp=sharing

# Documentació ACT07.1 i ACT07.2

En aquest document explico què he fet a les activitats 7.1 (ViewModel i observabilitat) i 7.2 (Filtre i Llista) de l'OrientaApp, i els conceptes que he après per fer-les. Ho he escrit amb paraules senzilles perquè ho pugui entendre qualsevol persona que comenci amb Kotlin.

## Com està organitzat el projecte

He separat el codi en tres carpetes, una per cada capa del patró MVVM:

- **`Model/`**: les dades i les regles.
  - `Usuari.kt`: la classe `Usuari` i el `RepositoriUsuaris`, que guarda la llista completa.
  - `Ambit.kt`: els àmbits possibles.
  - `FiltreUsuaris.kt`: els criteris del filtre.
  - `Comptes.kt`: els comptes registrats per al login.
  - `Validacions.kt`: les regles per comprovar els camps.
- **`ViewModel/`**: els "cervells" de les pantalles.
  - `LoginViewModel.kt`: la pantalla d'inici de sessió.
  - `RegistreViewModel.kt`: la pantalla de registre.
  - `UsuarisViewModel.kt`: la llista, el formulari i el filtre d'usuaris.
- **`view/`**: tot el que es veu.
  - Els Fragments de cada pantalla (`LoginFragment`, `RegistreFragment`, `UsuarisFragment`, `UsuariFragment`, `FiltreFragment`...).
  - `UsuarisAdapter.kt` i `UsuariHolder.kt`: la llista d'usuaris.
  - `ExtensionsVista.kt`: les funcions d'extensió de la vista.
  - `Navegacio.kt`: les funcions per canviar de pantalla.

---

# ACT07.1 — ViewModel i observabilitat

## Què he fet

He refet les pantalles de **Login** i **Registre** amb el patró MVVM. Ara els camps es validen i, si alguna cosa està malament, surt un missatge en vermell sota la caixa.

## Què és MVVM

MVVM vol dir Model - View - ViewModel. És una manera d'ordenar el codi perquè cada part tingui només una feina:

- **Model**: guarda les dades i les regles. Per exemple, quins comptes hi ha o com ha de ser un correu. No sap res de les pantalles.
- **View** (la vista): és la pantalla. Dibuixa les coses i avisa quan l'usuari prem un botó. No decideix res.
- **ViewModel**: és el que pensa. Rep el que ha escrit l'usuari, ho comprova amb el Model i diu a la vista què ha de mostrar.

Ho resumeixo així: **la vista avisa, el ViewModel decideix i la vista observa el resultat.**

Abans tot estava barrejat dins el Fragment. Ara, si vull canviar una regla, només toco el Model, i si vull canviar el disseny, només toco la vista.

## Què és un ViewModel

Un ViewModel és una classe que guarda les dades d'una pantalla i la lògica (les decisions). La gràcia és que **sobreviu quan girem el mòbil**: quan el mòbil gira, Android destrueix la pantalla i la torna a crear, però el ViewModel es queda igual, i per això no es perd el que hi havia.

A la 7.1 he fet dos ViewModels:

- **`LoginViewModel`**: té `entrar(usuari, contrasenya)`, que comprova els camps i mira si el compte existeix, i `navegacioFeta()`.
- **`RegistreViewModel`**: té `crearCompte(...)`, que comprova els sis camps alhora (usuari, nom, cognoms, contrasenya, telèfon i correu), i `navegacioFeta()`.

Una regla important: **el ViewModel no toca mai cap vista** (ni `findViewById`, ni `Toast`). Si guardés una vista i el mòbil girés, apuntaria a una pantalla que ja no existeix.

## Què és un LiveData

Un `LiveData` és com una capsa que guarda un valor i **avisa sola** a qui l'està mirant quan el valor canvia. Per exemple, `errorUsuari` guarda l'error del camp d'usuari. Quan el ViewModel hi posa un error, la pantalla se n'assabenta i el pinta.

Cada dada la declaro dues vegades:

```kotlin
private val _errorUsuari = MutableLiveData<Int?>()  // privat: només el ViewModel el pot canviar
val errorUsuari: LiveData<Int?> = _errorUsuari        // públic: la vista només el pot llegir
```

Així les dades només es poden canviar des d'un lloc, el ViewModel, i la vista no pot espatllar res.

Els errors són `Int?` perquè guardo l'id d'un text de `strings.xml` (per exemple `R.string.error_email`), o `null` si no hi ha error.

## Què és observar

Observar vol dir que la vista es queda "escoltant" un LiveData:

```kotlin
viewModel.errorUsuari.observe(viewLifecycleOwner) { error ->
    tilUsuari.mostraError(error)
}
```

Cada vegada que l'error canvia, el codi de dins les claus s'executa sol.

Faig servir `viewLifecycleOwner` i no `this` perquè la vista d'un Fragment es pot destruir i tornar a crear (per exemple, quan torno enrere) mentre el Fragment continua viu. Amb `viewLifecycleOwner`, quan la vista mor també es deixa d'escoltar, i no se'm dupliquen els avisos.

## Funcions d'extensió

Una funció d'extensió serveix per afegir una funció nova a una classe que no és meva, com si sempre l'hagués tingut.

A `Validacions.kt` he afegit regles a `String`:

```kotlin
fun String.esTelefonValid(): Boolean = length == 9 && all { it.isDigit() }

"612345678".esTelefonValid()   // true
```

A `ExtensionsVista.kt` he afegit funcions a `TextInputLayout` (la caixa de text de Material):

- `textEscrit()`: em dona el que hi ha escrit, o `""` si està buida.
- `mostraError(id)`: posa el missatge en vermell sota la caixa, o el treu si rep `null`.

## Les regles de validació

- **Tots els camps**: no poden estar buits.
- **Usuari**: mínim 3 caràcters i sense espais.
- **Contrasenya (registre)**: mínim 8 caràcters, amb lletres i números.
- **Nom i cognoms**: només lletres.
- **Telèfon**: exactament 9 xifres.
- **Correu**: format `nom@domini.ext`.
- **Login**: l'usuari i la contrasenya han de coincidir amb un compte registrat.

---

# ACT07.2 — Filtre i Llista

## Què he fet

He millorat la pantalla d'**Usuaris**:

- La llista d'usuaris es pot **filtrar** per nom, per rang d'edat i per àmbit, tot alhora.
- Hi ha una **lupa** a la barra per buscar per nom mentre escric.
- Puc **afegir**, **editar** i **esborrar** usuaris (amb la paperera o lliscant la fila).
- Quan hi ha un filtre posat surt una franja que diu "Mostrant X de Y usuaris" amb un botó per treure'l.
- Si cap usuari compleix el filtre, surt un missatge en lloc d'una pantalla en blanc.

He seguit l'estil dels apunts del professor.

## La llista: RecyclerView, Adapter i Holder

Per mostrar una llista a Android es fan servir tres peces:

- **`RecyclerView`**: és la llista que es veu a la pantalla. Es diu així perquè **recicla** les files: quan una fila surt per dalt en fer scroll, la torna a fer servir per baix amb dades noves.
- **Adapter** (`UsuarisAdapter`): fa de pont entre les dades i la llista. Diu quantes files hi ha i què va a cada una.
- **Holder** (`UsuariHolder`): guarda les vistes d'una sola fila (el nom, el detall i la paperera) per no haver de buscar-les cada vegada.

## Llista completa i llista visible

Una cosa que he après és que **filtrar no és esborrar**. Hi ha dues llistes:

- La **completa**: tots els usuaris. Està a `RepositoriUsuaris` i només canvia si afegeixo, edito o esborro.
- La **visible**: la completa després de passar pel filtre. És la que es mostra.

Sempre filtro **des de la llista completa**. Si filtrés la llista que ja està filtrada, els usuaris que he amagat ja no tornarien a sortir quan canviés el filtre.

## L'Adapter amb `updateList()`

Com als apunts, l'Adapter guarda la llista en una variable i té una funció per canviar-la sencera:

```kotlin
fun updateList(novaLlista: List<Usuari>) {
    usuaris = novaLlista
    notifyDataSetChanged()
}
```

`notifyDataSetChanged()` avisa la llista que ho ha de tornar a pintar tot. Els apunts diuen que és millor fer servir els `notify` concrets (`notifyItemInserted`, `notifyItemRemoved`...), excepte quan canvia **tota** la llista, que és el que passa quan filtro.

## L'àmbit amb una `enum class`

Una `enum class` és un tipus que només pot tenir uns valors concrets:

```kotlin
enum class Ambit(val nom: String) {
    INFORMATICA("Informàtica"), SANITAT("Sanitat"), EDUCACIO("Educació"),
    ART("Art i disseny"), ENGINYERIA("Enginyeria")
}
```

Així no puc escriure malament un àmbit (per exemple, "informatica" sense accent), perquè el compilador m'avisaria. `nom` és el text que es mostra a la pantalla.

## Un id per a cada usuari

Cada `Usuari` té un `id` que no es repeteix mai. El dona el repositori:

```kotlin
fun getNextId(): Int = nextId++   // dona el número i després li suma 1
```

L'id serveix per saber quin usuari és cada un, encara que la llista estigui filtrada i les posicions hagin canviat. Per això, quan toco una fila, l'Adapter passa **l'usuari sencer** i no la posició.

## Un ViewModel compartit

Les tres pantalles (llista, formulari i filtre) fan servir el mateix `UsuarisViewModel`:

```kotlin
private val viewModel: UsuarisViewModel by activityViewModels()
```

- `by viewModels()` dona un ViewModel per a cada pantalla (és el que vaig fer servir a Login i Registre).
- `by activityViewModels()` dona **el mateix** ViewModel a totes les pantalles de l'Activity.

Com que la meva app és una sola Activity amb Fragments, les tres pantalles comparteixen les mateixes dades. Si aplico un filtre a la pantalla Filtre, la llista ja el veu.

## El filtre de tres criteris

`FiltreUsuaris` és una `data class` amb els tres criteris. Té una funció `compleix` que diu si un usuari passa el filtre:

```kotlin
fun compleix(usuari: Usuari): Boolean =
    (text.isBlank() || usuari.nom.contains(text.trim(), ignoreCase = true)) &&
        usuari.edat in edatMin..edatMax &&
        (ambit == null || usuari.ambit == ambit)
```

El `&&` vol dir "i": l'usuari ha de complir **els tres** criteris alhora. Si el text està buit o l'àmbit és `null`, aquell criteri no filtra res.

## Events i estats: `enum` i `sealed class`

Un LiveData guarda l'últim valor i el torna a enviar quan algú comença a observar-lo. Això pot fer que un Toast surti dues vegades. Per evitar-ho he fet dues coses, com als apunts:

- Un **event** amb una enum: `AccioUsuari` (`AFEGIT`, `MODIFICAT`, `ELIMINAT`, `NONE`). La llista mostra el Toast i després crida `resetEvent()`, que el torna a `NONE`.
- Un **estat** del formulari amb una `sealed class`:

```kotlin
sealed class EstatFormulari {
    object Idle : EstatFormulari()      // en repòs, sense errors
    object Desat : EstatFormulari()     // s'ha guardat bé
    data class Error(val errors: ErrorsUsuari) : EstatFormulari()   // hi ha errors
}
```

Una `sealed class` és com una enum, però cada opció pot portar dades diferents. `Error` porta els errors de cada camp. `Idle` i `Desat` són `object` perquè no porten dades i sempre són iguals. Després de `Desat`, el formulari crida `resetEstat()` perquè no es tanqui sol la propera vegada que l'obri.

## Passar l'id per arguments per editar

Per obrir el formulari d'edició, li passo l'id de l'usuari dins els **arguments** del Fragment:

```kotlin
companion object {
    fun nou() = UsuariFragment()
    fun editar(id: Int) = UsuariFragment().apply {
        arguments = bundleOf(ARG_ID to id)
    }
}
```

El formulari llegeix l'id i el ViewModel busca l'usuari amb `getUsuariById(id)`. Si no hi ha id, vol dir que és un usuari nou. Els arguments no es perden quan es gira el mòbil.

## La cerca amb `SearchView`

La lupa és un `SearchView` dins la barra. Al menú ho indico amb `app:actionViewClass="androidx.appcompat.widget.SearchView"`.

Per escoltar el que s'escriu faig servir un `object` i no una lambda, perquè `OnQueryTextListener` té **dos** mètodes (`onQueryTextSubmit` i `onQueryTextChange`) i una lambda només pot substituir interfícies d'un sol mètode. A cada lletra crido `viewModel.canviaText(...)`, que només canvia el text del filtre.

## Esborrar lliscant (swipe)

Per esborrar lliscant la fila faig servir `ItemTouchHelper.SimpleCallback`:

- El primer número (`0`) vol dir que les files no es poden arrossegar per canviar-les d'ordre.
- `LEFT or RIGHT` vol dir que es poden lliscar cap als dos costats.
- A `onSwiped` agafo la posició de la fila i comprovo que no sigui `NO_POSITION` (que la fila encara existeixi).
- Abans d'esborrar surt un diàleg de confirmació. Si cancel·lo, crido `notifyItemChanged` perquè la fila torni al seu lloc.
- Al final, `attachToRecyclerView(llista)` connecta tot això amb la llista.

## Chips i RangeSlider

- Un **chip** és un botó petit i arrodonit de Material. Per triar l'àmbit faig servir un `ChipGroup` amb `singleSelection="true"`, perquè només se'n pugui marcar un. A `ExtensionsVista.kt` tinc `ambitMarcat()` i `marcaAmbit()` per passar d'un chip a un `Ambit` i al revés.
- Un **RangeSlider** és una barra amb dos punts que es poden moure. El faig servir per triar l'edat mínima i la màxima (de 12 a 99).

## Accessibilitat

- **Paperera**: té el `contentDescription` "Esborrar Pep", perquè TalkBack digui a qui s'esborrarà.
- **Cada fila**: té l'acció "editar" amb `replaceAccessibilityAction`, perquè TalkBack digui "toca dues vegades per editar".
- **Resum del filtre**: té `accessibilityLiveRegion="polite"`, perquè TalkBack el llegeixi sol quan canvia.
- **Llista buida**: surt un missatge, perquè no quedi una pantalla en blanc sense explicació.
- **Treure filtre**: hi ha un botó a la franja per treure el filtre amb un sol toc.
- **Àmbit**: faig servir chips en lloc de text, així no cal escriure ni encertar els accents.
- **Rang d'edat**: té `labelFor` i un text "Entre X i Y anys", perquè la barra tingui un nom i el valor es pugui llegir.
- **Swipe**: també hi ha la paperera, perquè no tothom pot lliscar el dit.

## Com ho he provat

1. Obrir Usuaris: surten els 6 usuaris i no hi ha franja.
2. Buscar "a" amb la lupa: surten 4 de 6.
3. Filtrar edat de 18 a 30 i Informàtica: surten Pep i Aina.
4. Filtrar edat de 90 a 99: surt el missatge de llista buida.
5. Prémer "Treure filtre": tornen a sortir tots.
6. Afegir un usuari amb els camps buits: surten els quatre errors alhora.
7. Afegir un usuari ben omplert: torna a la llista i surt el Toast "Usuari afegit" una sola vegada.
8. Editar un usuari amb un filtre posat: s'edita l'usuari correcte.
9. Lliscar una fila i cancel·lar: la fila torna al seu lloc.
10. Girar el mòbil a cada pantalla: no es perd el filtre ni el que he escrit.

---

# ACT08.1 — Retrofit

## Què he fet

He canviat d'on surten les dades: abans `RepositoriUsuaris` guardava la llista en memòria, dins de l'app. Ara els usuaris i els qüestionaris venen d'un **servidor real** per internet, amb **Retrofit**. Carregar, afegir, editar i esborrar ja no és instantani: és una petició que triga una mica i que pot fallar (per exemple, si no hi ha connexió).

## Què és Retrofit

Retrofit és una llibreria que converteix una interfície de Kotlin en peticions HTTP de veritat. Jo només escric **què** vull demanar; Retrofit s'encarrega de muntar la petició, enviar-la i convertir la resposta (JSON) en objectes Kotlin.

Tot això viu a `service/`:

- **`UService.kt`**: la interfície amb totes les rutes del servidor.
- **`Api.kt`**: qui crea i guarda la instància de Retrofit.

## La interfície `UService`

Cada funció representa una ruta del servidor. L'anotació diu el verb HTTP i la ruta; la funció diu què s'envia i què es rep:

```kotlin
interface UService {
    @GET("usuaris")
    suspend fun llistaUsuaris(): Response<List<Usuari>>

    @GET("usuaris/{idusuari}")
    suspend fun getUsuari(@Path("idusuari") idusuari: Int): Response<Usuari>

    @POST("usuaris")
    suspend fun afegirUsuari(@Body usuari: Usuari): Response<Usuari>

    @PUT("usuaris/{idusuari}")
    suspend fun updateUsuari(@Path("idusuari") idusuari: Int, @Body usuari: Usuari): Response<Usuari>

    @DELETE("usuaris/{idusuari}")
    suspend fun deleteUsuari(@Path("idusuari") idusuari: Int): Response<Unit>
}
```

- `@GET`, `@POST`, `@PUT`, `@DELETE` diuen quin verb HTTP fa servir cada petició, com als apunts.
- `@Path("idusuari")` substitueix `{idusuari}` de la ruta pel valor que li passo (per exemple, `usuaris/3`).
- `@Body` diu que aquell paràmetre s'envia convertit a JSON dins la petició (per crear o actualitzar).
- `Response<T>` no és directament l'usuari: és **tota la resposta HTTP** (codi, capçaleres i cos). Així puc mirar `resposta.isSuccessful` i `resposta.code()` abans de fer servir `resposta.body()`.
- Totes són `suspend fun`: només es poden cridar des d'una corrutina, mai directament. Per als qüestionaris hi ha les mateixes cinc rutes (`llistaQuestionaris`, `getQuestionari`, `afegirQuestionari`, `updateQuestionari`, `deleteQuestionari`).

## `Api`: una sola instància de Retrofit

Crear un client de Retrofit no és gratis (llegeix configuració, prepara el conversor...), així que no en vull un de nou cada vegada que faig una petició. `Api` el crea **una sola vegada** i el reutilitza sempre:

```kotlin
class Api {
    companion object {
        private var api: UService? = null

        @Synchronized
        fun API(): UService {
            if (api == null) {
                val gsondateformat = GsonBuilder()
                    .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
                    .create()

                api = Retrofit.Builder()
                    .addConverterFactory(GsonConverterFactory.create(gsondateformat))
                    .baseUrl("http://82.70.72.145:3001/")
                    .build()
                    .create(UService::class.java)
            }
            return api!!
        }
    }
}
```

- `companion object` fa que `api` i la funció `API()` siguin compartits per tota l'aplicació, no d'una instància concreta de `Api`.
- La primera vegada que algú crida `Api.API()`, `api` és `null` i es construeix el `Retrofit`. Les següents vegades, com que `api` ja no és `null`, es retorna directament el que hi havia: per això només n'hi ha un.
- `@Synchronized` evita que, si dos trossos de codi criden `Api.API()` alhora just abans que n'hi hagi cap de creat, s'acabin creant dos clients Retrofit a la vegada.
- `GsonConverterFactory` és qui tradueix el JSON que arriba del servidor a classes Kotlin (`Usuari`, `Questionari`) i al revés. Li dic el format de data (`"yyyy-MM-dd'T'HH:mm:ss"`) perquè sense indicar-ho, Gson no sap com llegir les dates que envia el servidor.
- Per fer una petició, sempre és `Api.API().nomDeLaFuncio(...)`, mai `UService(...)` directament: la interfície només descriu què es pot demanar, qui ho sap fer de veritat és la instància que crea Retrofit.

## Corrutines: perquè no es pengi la pantalla

Una petició a internet pot trigar. Si es fes al fil principal (el que dibuixa la pantalla), l'app es quedaria congelada fins que arribés la resposta. Per evitar-ho faig servir **corrutines**, que deixen el fil principal lliure mentre s'espera la resposta.

Totes les funcions de `UService` són `suspend fun`: és Kotlin dient que aquesta funció pot "pausar-se" sense bloquejar el fil que la crida, i continuar quan arribi la resposta. Per cridar-les fa falta estar dins una corrutina.

## `viewModelScope`: on viuen les corrutines

Cada ViewModel pot llançar corrutines amb `viewModelScope.launch { ... }`. La gràcia de `viewModelScope` és que està lligat al cicle de vida del ViewModel: si el ViewModel es destrueix (per exemple, surto de la pantalla), la corrutina es cancel·la sola, i així no intento actualitzar un `LiveData` que ja ningú observa.

Dins de la corrutina, faig la petició amb `withContext(Dispatchers.IO)`:

```kotlin
viewModelScope.launch {
    val resposta = withContext(Dispatchers.IO) { peticio() }
    ...
}
```

`Dispatchers.IO` és el grup de fils pensat per a operacions lentes com la xarxa o els fitxers. `withContext` mou només aquell tros de codi a aquest fil, i quan la petició acaba, torna sol al fil des d'on s'havia cridat, per poder actualitzar el `LiveData` amb normalitat.

## `CarregaXarxa.kt`: la part que es repetia

`UsuarisViewModel` i `QuestionarisViewModel` necessitaven exactament el mateix mecanisme dues vegades: llançar la corrutina, fer la petició, mirar si ha anat bé i, si no, distingir quin tipus d'error ha estat (de servidor, de connexió o de format de resposta) per mostrar un missatge adequat.

En comptes de repetir-ho a cada ViewModel, ho he tret a `viewmodel/CarregaXarxa.kt` com a **funcions d'extensió de `ViewModel`** (no una classe base, com als apunts d'extensions): afegeixen una funció nova a `ViewModel` sense haver d'heretar de res.

```kotlin
fun <T> ViewModel.carregarLlista(
    error: MutableLiveData<String?>,
    estatCarrega: MutableLiveData<EstatCarrega>,
    peticio: suspend () -> Response<List<T>>,
    alRebre: (List<T>) -> Unit
) {
    viewModelScope.launch {
        try {
            val resposta = withContext(Dispatchers.IO) { peticio() }
            if (resposta.isSuccessful) {
                alRebre(resposta.body().orEmpty())
                error.value = null
                estatCarrega.value = EstatCarrega.CARREGAT
            } else {
                error.value = "Error del servidor: ${resposta.code()}"
                estatCarrega.value = EstatCarrega.ERROR
            }
        } catch (exception: HttpException) {
            error.value = "Error del servidor: ${exception.code()}"
            estatCarrega.value = EstatCarrega.ERROR
        } catch (exception: IOException) {
            error.value = "No s'ha pogut connectar: ${exception.message}"
            estatCarrega.value = EstatCarrega.ERROR
        }
        // ...i el mateix patró per JsonParseException i CancellationException.
    }
}
```

- `fun <T> ViewModel.carregarLlista(...)` vol dir que és una funció genèrica (serveix per a llistes d'`Usuari`, de `Questionari` o de qualsevol altra cosa) que s'afegeix a tots els `ViewModel`. Per cridar-la, no cal passar-li el ViewModel: ja la crido com si fos un mètode seu, perquè `this` dins la funció és el ViewModel que la crida, i per això pot fer servir `viewModelScope` directament.
- Rep els `LiveData` que ha d'actualitzar (`error`, `estatCarrega`) i dues funcions: `peticio`, que diu quina crida de `UService` fer, i `alRebre`, que diu què fer amb la llista si tot va bé. Així cada ViewModel decideix **què** es crida i **què** es fa amb el resultat, però la part de corrutina i gestió d'errors és sempre la mateixa.
- `CancellationException` es torna a llançar (`throw exception`) en lloc de tractar-la com un error, perquè és el mecanisme normal amb què Android cancel·la una corrutina (per exemple, en destruir el ViewModel); si la capturés com un error més, sortiria un missatge d'error fals cada vegada que es cancel·la una petició en curs.
- Hi ha una segona funció bessona, `executarCanvi`, amb la mateixa estructura però per a una alta, modificació o eliminació (una petició que no torna una llista, sinó una resposta `Response<*>`), i amb un paràmetre opcional `alAcabar: (Boolean) -> Unit` perquè la pantalla sàpiga si l'operació s'ha completat o no.

## Com ho fa servir cada ViewModel

A `UsuarisViewModel`, carregar la llista és només dir quina petició fer i què fer amb la resposta; la resta ja ho fa `carregarLlista`:

```kotlin
fun carregarUsuaris() {
    _estatCarrega.value = EstatCarrega.CARREGANT
    _error.value = null
    carregarLlista(
        _error,
        _estatCarrega,
        { Api.API().llistaUsuaris() }
    ) { usuaris ->
        totsUsuaris = usuaris.map(::aplicarDadesLocals)
        actualitzaLlista(filtreActual)
    }
}
```

I esborrar un usuari és igual d'esquemàtic amb `executarCanvi`:

```kotlin
fun eliminar(usuari: Usuari, filtre: FiltreUsuaris) {
    executarCanvi(
        _error,
        { Api.API().deleteUsuari(usuari.id) },
        {
            totsUsuaris = totsUsuaris.filterNot { it.id == usuari.id }
            actualitzaLlista(filtre)
            _accioEvent.value = AccioUsuari.ELIMINAT
        }
    )
}
```

`QuestionarisViewModel` fa servir exactament les mateixes dues funcions (`carregarQuestionaris`, `eliminar`, `afegir`, `editar`), canviant només quina petició de `UService` crida i com actualitza la seva pròpia llista (`totsQuestionaris`). El CRUD (què es crea, què es substitueix, quin filtre es reaplica) continua decidint-ho cada ViewModel; només la part de "com parlar amb el servidor i interpretar l'error" és compartida.

## `EstatCarrega`: saber si encara s'està esperant

Com que ara les dades triguen a arribar, necessito que la pantalla sàpiga en quin moment està:

```kotlin
enum class EstatCarrega { CARREGANT, CARREGAT, ERROR }
```

Quan `estatCarrega` és `CARREGANT`, la pantalla pot mostrar una barra de progrés; quan és `ERROR`, mostra el missatge guardat a `error`; quan és `CARREGAT`, mostra la llista amb normalitat. Sense això, mentre arriba la resposta la pantalla es veuria buida sense cap explicació, com si no hi hagués cap usuari.

## Com ho he provat

1. Obrir Usuaris amb el mòbil connectat a internet: surt una càrrega breu i després la llista d'usuaris del servidor.
2. Posar el mòbil en mode avió i tornar a obrir Usuaris: surt el missatge "No s'ha pogut connectar...".
3. Afegir un usuari: triga una mica més que abans (ara és una petició real) i, quan el servidor confirma, apareix a la llista.
4. Esborrar un usuari i tornar a obrir l'app: ja no hi és, perquè s'ha esborrat al servidor, no només en memòria.
5. Editar un usuari dues vegades seguides molt ràpid, sortint de la pantalla abans que acabi la primera petició: no peta ni surt cap error estrany, gràcies a que `viewModelScope` cancel·la la corrutina sola.
