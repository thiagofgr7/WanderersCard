package com.wandererscard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wandererscard.app.data.CharacterStore
import com.wandererscard.app.domain.CharacterSheet
import com.wandererscard.app.domain.Element
import com.wandererscard.app.domain.FeatureEntry
import com.wandererscard.app.ui.WanderersTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.UUID

enum class Route(val label: String, val mark: String) {
    CHARACTERS("Fichas", "▤"), ROLLS("Rolagens", "⚄"), RULES("Regras", "⌕"), SETTINGS("Ajustes", "⚙")
}

data class AppPreferences(val theme: String = "system", val animations: Boolean = true, val sound: Boolean = true)

enum class LibraryTarget { POWER, ABILITY, COMPLICATION }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WanderersApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WanderersApp() {
    val context = LocalContext.current
    var route by remember { mutableStateOf(Route.CHARACTERS) }
    var characters by remember { mutableStateOf(emptyList<CharacterSheet>()) }
    var dataLoaded by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf(false) }
    var prefs by remember { mutableStateOf(readPreferences(context)) }
    var helpOpen by remember { mutableStateOf(false) }
    var libraryTarget by remember { mutableStateOf<LibraryTarget?>(null) }
    var exportSheet by remember { mutableStateOf<CharacterSheet?>(null) }
    val selected = characters.firstOrNull { it.id == selectedId }
    val isDark = when (prefs.theme) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }
    val element = Element.fromLabel(selected?.element ?: Element.FIRE.label)

    LaunchedEffect(Unit) {
        characters = withContext(Dispatchers.IO) { CharacterStore.load(context) }
        dataLoaded = true
    }
    LaunchedEffect(characters, dataLoaded) {
        if (dataLoaded) {
            delay(120)
            withContext(Dispatchers.IO) { CharacterStore.save(context, characters) }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        val sheet = exportSheet
        if (uri != null && sheet != null) runCatching {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(CharacterStore.exportText(sheet)) }
        }
        exportSheet = null
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("Não foi possível ler o arquivo")
            val imported = CharacterStore.importText(text)
            characters = characters + imported
            selectedId = imported.id
            editing = true
            route = Route.CHARACTERS
        }.onFailure { error -> android.widget.Toast.makeText(context, error.message ?: "Falha ao importar", android.widget.Toast.LENGTH_LONG).show() }
    }

    WanderersTheme(element = element, dark = isDark) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(if (editing && selected != null) selected.name.ifBlank { "Nova ficha" } else "WanderersCard") },
                    navigationIcon = {
                        if (editing) TextButton(onClick = { editing = false; selectedId = null }) { Text("‹ Fichas") }
                    },
                    actions = { TextButton(onClick = { helpOpen = true }) { Text("Ajuda") } }
                )
            },
            bottomBar = {
                NavigationBar {
                    Route.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = route == destination && !editing,
                            onClick = { route = destination; editing = false; libraryTarget = null },
                            icon = { Text(destination.mark, style = MaterialTheme.typography.titleMedium) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when {
                    editing && selected != null -> EditorScreen(
                        sheet = selected,
                        animations = prefs.animations,
                        sound = prefs.sound,
                        onChange = { changed -> characters = characters.map { if (it.id == changed.id) changed else it } },
                        onExport = { exportSheet = selected; exportLauncher.launch((selected.name.ifBlank { "wanderers-personagem" }) + ".txt") },
                        onAddFromBook = { target -> libraryTarget = target; route = Route.RULES; editing = false },
                        onOpenHelp = { helpOpen = true }
                    )
                    else -> when (route) {
                        Route.CHARACTERS -> DashboardScreen(
                            characters = characters,
                            onNew = {
                                val blank = CharacterSheet()
                                val ready = blank.copy(currentPv = blank.maxPv(), currentPd = blank.maxPd())
                                characters = characters + ready; selectedId = ready.id; editing = true
                            },
                            onOpen = { sheet -> selectedId = sheet.id; editing = true },
                            onImport = { importLauncher.launch(arrayOf("text/plain", "text/*")) },
                            onExport = { sheet -> exportSheet = sheet; exportLauncher.launch((sheet.name.ifBlank { "wanderers-personagem" }) + ".txt") },
                            onDelete = { sheet -> characters = characters.filterNot { it.id == sheet.id } }
                        )
                        Route.ROLLS -> RollerScreen(animations = prefs.animations, sound = prefs.sound)
                        Route.RULES -> RulesScreen(
                            target = libraryTarget,
                            character = selected,
                            onAdd = { entry, target ->
                                val active = selected
                                if (active != null) {
                                    val normalized = entry.copy(source = entry.source.ifBlank { "Livro de regras" }, rulePage = entry.rulePage)
                                    val updated = when (target) {
                                        LibraryTarget.POWER -> active.copy(powers = active.powers + normalized)
                                        LibraryTarget.ABILITY -> active.copy(elementalAbilities = active.elementalAbilities + normalized)
                                        LibraryTarget.COMPLICATION -> if (active.complications.size < 2) active.copy(complications = active.complications + normalized) else active
                                    }
                                    characters = characters.map { if (it.id == updated.id) updated else it }
                                    selectedId = updated.id
                                    editing = true
                                    route = Route.CHARACTERS
                                    libraryTarget = null
                                }
                            }
                        )
                        Route.SETTINGS -> SettingsScreen(
                            preferences = prefs,
                            onChange = { next -> prefs = next; writePreferences(context, next) },
                            onHelp = { helpOpen = true }
                        )
                    }
                }
            }
        }
    }

    if (helpOpen) AlertDialog(
        onDismissRequest = { helpOpen = false },
        title = { Text("Ajuda rápida") },
        text = { Text("Fichas, rolagens e regras ficam disponíveis pela barra inferior. Abra uma ficha e escolha a seção pelas abas. Os dados ficam salvos somente neste aparelho. Em Regras, pesquise o livro offline e adicione um trecho à ficha para completar os campos mecânicos.") },
        confirmButton = { TextButton(onClick = { helpOpen = false }) { Text("Entendi") } }
    )
}

private fun readPreferences(context: android.content.Context): AppPreferences {
    val store = context.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE)
    return AppPreferences(store.getString("theme", "system") ?: "system", store.getBoolean("animations", true), store.getBoolean("sound", true))
}

private fun writePreferences(context: android.content.Context, value: AppPreferences) {
    context.getSharedPreferences("settings", android.content.Context.MODE_PRIVATE).edit()
        .putString("theme", value.theme).putBoolean("animations", value.animations).putBoolean("sound", value.sound).apply()
}
