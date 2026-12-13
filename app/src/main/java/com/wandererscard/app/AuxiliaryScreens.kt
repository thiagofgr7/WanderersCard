package com.wandererscard.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wandererscard.app.domain.CharacterSheet
import com.wandererscard.app.domain.FeatureEntry
import com.wandererscard.app.domain.Element
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import kotlin.random.Random
import java.io.File

@Composable
fun DashboardScreen(
    characters: List<CharacterSheet>,
    onNew: () -> Unit,
    onOpen: (CharacterSheet) -> Unit,
    onImport: () -> Unit,
    onExport: (CharacterSheet) -> Unit,
    onDelete: (CharacterSheet) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = onNew, modifier = Modifier.weight(1f)) { Text("+ Novo personagem") }
            OutlinedButton(onClick = onImport) { Text("Importar") }
        }
        Text("Suas fichas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
        if (characters.isEmpty()) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Comece sua jornada", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Crie uma ficha local. Seus personagens não saem deste aparelho, a menos que você exporte um arquivo para compartilhar.")
                    Button(onClick = onNew) { Text("Criar personagem") }
                }
            }
        } else LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
            items(characters, key = { it.id }) { sheet ->
                Card(onClick = { onOpen(sheet) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CharacterAvatar(sheet.photoUri, sheet.name, 52.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(sheet.name.ifBlank { "Personagem sem nome" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onExport(sheet) }) { Text("Exportar") }
                        }
                        Text("${sheet.characterClass} · ${sheet.element} · Nível ${sheet.level}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = { onOpen(sheet) }, label = { Text("PV ${sheet.currentPv}/${sheet.maxPv()}") })
                            AssistChip(onClick = { onOpen(sheet) }, label = { Text("PD ${sheet.currentPd}/${sheet.maxPd()}") })
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { onDelete(sheet) }) { Text("Excluir") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(preferences: AppPreferences, onChange: (AppPreferences) -> Unit, onHelp: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Acessibilidade e preferências", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aparência", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("Tema")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("system" to "Sistema", "light" to "Claro", "dark" to "Escuro").forEach { (value, label) ->
                        FilterChip(selected = preferences.theme == value, onClick = { onChange(preferences.copy(theme = value)) }, label = { Text(label) })
                    }
                }
                HorizontalDivider()
                SettingSwitch("Reduzir animações", !preferences.animations) { onChange(preferences.copy(animations = !it)) }
                SettingSwitch("Efeitos sonoros nas rolagens", preferences.sound) { onChange(preferences.copy(sound = it)) }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Ajuda e leitura", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text("O aplicativo respeita o tamanho de fonte configurado no Android. Os botões de ajuda explicam as telas e os dados ficam no armazenamento privado do app.")
                OutlinedButton(onClick = onHelp) { Text("Abrir ajuda") }
            }
        }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked, modifier = Modifier)
    }
}

@Composable
fun RollerScreen(animations: Boolean, sound: Boolean) {
    val sides = listOf(20, 12, 10, 8, 6, 4)
    var counts by remember { mutableStateOf(sides.associateWith { 0 }) }
    var keepMode by remember { mutableStateOf("Somar tudo") }
    var keepText by remember { mutableStateOf("1") }
    var result by remember { mutableStateOf("") }
    var face by remember { mutableIntStateOf(0) }
    var rolling by remember { mutableStateOf(false) }
    LaunchedEffect(result, animations) {
        if (!animations) { rolling = false; return@LaunchedEffect }
        if (result.isNotBlank() && rolling) {
            val finalFace = face
            repeat(9) {
                face = Random.nextInt(1, 21)
                delay(55)
            }
            face = finalFace
            rolling = false
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Rolagens customizadas", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Escolha dados diferentes, some tudo ou mantenha apenas alguns resultados.")
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                sides.forEach { die ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("d$die", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { counts = counts + (die to ((counts[die] ?: 0) - 1).coerceAtLeast(0)) }, enabled = (counts[die] ?: 0) > 0) { Text("−") }
                        Text("${counts[die] ?: 0}", modifier = Modifier.widthIn(min = 24.dp), style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { counts = counts + (die to ((counts[die] ?: 0) + 1).coerceAtMost(100)) }) { Text("+") }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Somar tudo", "Manter maiores", "Manter menores").forEach { mode ->
                FilterChip(selected = keepMode == mode, onClick = { keepMode = mode }, label = { Text(mode) })
            }
        }
        if (keepMode != "Somar tudo") OutlinedTextField(keepText, { keepText = it.filter(Char::isDigit).take(3) }, label = { Text("Quantidade para manter") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        Button(onClick = {
            val all = sides.flatMap { die -> List(counts[die] ?: 0) { Random.nextInt(1, die + 1) } }
            if (all.isNotEmpty()) {
                val chosen = when (keepMode) {
                    "Manter maiores" -> all.sortedDescending().take((keepText.toIntOrNull() ?: 1).coerceIn(1, all.size))
                    "Manter menores" -> all.sorted().take((keepText.toIntOrNull() ?: 1).coerceIn(1, all.size))
                    else -> all
                }
                result = "${chosen.joinToString(" + ")} = ${chosen.sum()}"
                face = chosen.sum()
                rolling = animations
                playDiceSound(sound)
            } else { result = "Escolha ao menos um dado."; rolling = false }
        }, enabled = !rolling, modifier = Modifier.fillMaxWidth()) { Text(if (rolling) "Rolando…" else "Rolar dados") }
        if (result.isNotBlank()) {
            if (animations && face > 0) Text(
                if (rolling) "⚄ $face" else "Resultado: $face",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(result, style = MaterialTheme.typography.titleMedium)
        }
    }
}

fun playDiceSound(enabled: Boolean) {
    if (!enabled) return
    runCatching {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
        Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, 150)
    }
}

@Composable
fun RulesScreen(target: LibraryTarget?, character: CharacterSheet?, onAdd: (FeatureEntry, LibraryTarget) -> Unit) {
    val context = LocalContext.current
    val pages = remember { loadRuleIndex(context) }
    var query by remember { mutableStateOf("") }
    var selectedPage by remember { mutableIntStateOf(1) }
    var showPageBrowser by remember(target) { mutableStateOf(target == null) }
    var bookPresets by remember(target) { mutableStateOf(emptyList<BookPreset>()) }
    var selectedCategory by remember(target) { mutableStateOf("Todos") }
    var presetsLoading by remember(target) { mutableStateOf(target != null) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(target) {
        if (target != null) {
            presetsLoading = true
            bookPresets = withContext(Dispatchers.IO) { BookCatalog.presets(context).filter { it.target == target } }
            presetsLoading = false
        }
    }
    val results = remember(query, pages) {
        if (query.isBlank()) emptyList() else pages.mapNotNull { page ->
            val index = page.text.indexOf(query, ignoreCase = true)
            if (index < 0) null else page.copy(snippet = page.text.substring((index - 100).coerceAtLeast(0), (index + query.length + 180).coerceAtMost(page.text.length)))
        }.take(40)
    }
    LaunchedEffect(selectedPage) {
        loading = true
        pageBitmap = withContext(Dispatchers.IO) { renderBookPage(context, selectedPage) }
        loading = false
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        Text("Livro de regras", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), label = { Text("Buscar no livro") }, singleLine = true)
        if (target != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !showPageBrowser, onClick = { showPageBrowser = false }, label = { Text("Presets individuais") })
                FilterChip(selected = showPageBrowser, onClick = { showPageBrowser = true }, label = { Text("Ler o livro") })
            }
        }
        if (target != null && !showPageBrowser) {
            val categories = when (target) {
                LibraryTarget.POWER -> listOf("Classe", "Caminho", "Origem", "Andarilho", "Elemental")
                LibraryTarget.ABILITY -> listOf("Elemental")
                LibraryTarget.COMPLICATION -> BookCatalog.complicationCategories
            }
            val filtered = bookPresets.filter { preset ->
                val domainAllowed = when (target) {
                    LibraryTarget.POWER -> preset.category != "Elemental" || preset.element.isBlank() || matchesElement(preset.element, character?.element.orEmpty())
                    LibraryTarget.ABILITY -> preset.element.isBlank() || matchesElement(preset.element, character?.element.orEmpty()) || (character?.awakened == true && Element.fromLabel(character.element) == Element.NATURE)
                    LibraryTarget.COMPLICATION -> character?.complications?.size?.let { it < 2 } ?: true
                }
                domainAllowed && (selectedCategory == "Todos" || preset.category == selectedCategory) &&
                    (query.isBlank() || preset.name.contains(query, true) || preset.group.contains(query, true) || preset.description.contains(query, true))
            }
            if (presetsLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
            else if (target == LibraryTarget.COMPLICATION && (character?.complications?.size ?: 0) >= 2) Text("O personagem já atingiu o limite de duas complicações (p. 138).", modifier = Modifier.padding(14.dp))
            else if (filtered.isEmpty()) Text("Nenhum preset encontrado para este filtro e dom elemental.", modifier = Modifier.padding(14.dp))
            else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 14.dp)) {
                item(key = "category-filters") {
                    Row(Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (listOf("Todos") + categories).forEach { category ->
                            FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category }, label = { Text(category) })
                        }
                    }
                }
                items(filtered, key = { it.id }) { preset ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(preset.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${preset.category} · ${preset.group} · p. ${preset.page}${if (preset.featureLevel > 0) " · Nível ${preset.featureLevel}" else ""}${if (preset.cd > 0) " · CD ${preset.cd}" else ""}${if (preset.pdCost > 0) " · ${preset.pdCost} PD" else ""}${if (preset.actionCost > 0) " · Custo de ação: ${preset.actionCost} PA" else ""}", color = MaterialTheme.colorScheme.primary)
                            listOfNotNull(preset.range.takeIf(String::isNotBlank)?.let { "Alcance: $it" }, preset.affectedTargets.takeIf(String::isNotBlank)?.let { "Alvo: $it" }, preset.area.takeIf(String::isNotBlank)?.let { "Área: $it" }, preset.duration.takeIf(String::isNotBlank)?.let { "Duração: $it" }, preset.resistanceTest.takeIf(String::isNotBlank)?.let { "TR: $it" }).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                            Text(preset.description, maxLines = 5, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { selectedPage = preset.page; showPageBrowser = true }) { Text("Ver página") }
                                Button(onClick = { onAdd(preset.feature(), target) }) { Text("Adicionar") }
                            }
                        }
                    }
                }
            }
        } else if (query.isNotBlank()) LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results, key = { it.page }) { result ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Página ${result.page}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(result.snippet, maxLines = 4, style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { selectedPage = result.page }) { Text("Abrir página") }
                    }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { selectedPage = (selectedPage - 1).coerceAtLeast(1) }, enabled = selectedPage > 1) { Text("‹ Anterior") }
                Text("Página $selectedPage de ${pages.size}")
                TextButton(onClick = { selectedPage = (selectedPage + 1).coerceAtMost(pages.size) }, enabled = selectedPage < pages.size) { Text("Próxima ›") }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            pageBitmap?.let { bitmap ->
                androidx.compose.foundation.Image(bitmap.asImageBitmap(), contentDescription = "Página $selectedPage do livro de regras", modifier = Modifier.fillMaxWidth().weight(1f))
            }
            if (target != null) Text("Use ‘Presets individuais’ para adicionar um poder ou habilidade completa à ficha.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun matchesElement(entryElement: String, characterElement: String): Boolean {
    fun normalize(value: String) = when {
        value.contains("relâmpago", true) || value.contains("eletricidade", true) -> "eletricidade"
        else -> value.trim().substringBefore('(').lowercase()
    }
    if (entryElement.contains("múltiplos", true) || entryElement.contains("todos", true)) return true
    return entryElement.split(Regex("[,/;]|\\bou\\b|\\be\\b", RegexOption.IGNORE_CASE))
        .any { normalize(it) == normalize(characterElement) }
}

private data class RulePage(val page: Int, val text: String, val snippet: String = "")

private fun loadRuleIndex(context: Context): List<RulePage> = runCatching {
    val json = context.assets.open("rules_index.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
    val array = JSONArray(json)
    (0 until array.length()).map { i -> array.getJSONObject(i).let { RulePage(it.getInt("page"), it.getString("text")) } }
}.getOrDefault(emptyList())

private fun renderBookPage(context: Context, pageNumber: Int): Bitmap? = runCatching {
    val file = File(context.cacheDir, "wanderers-book.pdf")
    if (!file.exists() || file.length() < 1000) context.assets.open("Wanderers-RPG.pdf").use { input -> file.outputStream().use(input::copyTo) }
    ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
        PdfRenderer(descriptor).use { renderer ->
            val page = renderer.openPage((pageNumber - 1).coerceIn(0, renderer.pageCount - 1))
            val width = 1000
            val height = (width.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            bitmap
        }
    }
}.getOrNull()

private data class RollLine(val count: Int, val sides: Int)
