package com.wandererscard.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.wandererscard.app.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.random.Random

private val SHEET_SECTIONS = listOf("Atributos", "Perícias", "Poderes", "Elementais", "Itens", "Complicações", "Anotações", "Combate", "Dados")

@Composable
fun EditorScreen(sheet: CharacterSheet, animations: Boolean, sound: Boolean, onChange: (CharacterSheet) -> Unit, onExport: () -> Unit,
                 onAddFromBook: (LibraryTarget) -> Unit, onOpenHelp: () -> Unit) {
    var section by remember(sheet.id) { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf("") }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var result by remember { mutableStateOf("") }
    var diceFace by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let {
        runCatching { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        onChange(sheet.copy(photoUri = it.toString()))
    } }
    LaunchedEffect(result, animations) {
        if (result.isNotBlank() && animations) {
            repeat(8) {
                diceFace = Random.nextInt(1, 21)
                delay(55)
            }
            diceFace = 0
        }
    }
    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = section, edgePadding = 10.dp) {
            SHEET_SECTIONS.forEachIndexed { index, label -> Tab(section == index, { section = index }, text = { Text(label) }) }
        }
        when (section) {
            0 -> AttributesSection(sheet, onChange, onExport) { photoPicker.launch(arrayOf("image/*")) }
            1 -> SkillsSection(sheet, onChange) { result = it; playDiceSound(sound) }
            2 -> FeatureListSection("Poderes", "Poderes de Classe, Caminho, Andarilho ou Elementais.", sheet.powers,
                { dialog = "power"; selectedIndex = -1 }, { onAddFromBook(LibraryTarget.POWER) },
                { selectedIndex = it; dialog = "power" }, { i -> onChange(sheet.copy(powers = sheet.powers.filterIndexed { index, _ -> index != i })) })
            3 -> FeatureListSection("Habilidades elementais", "CD, custo em PD, ação, elemento e descrição.", sheet.elementalAbilities,
                { dialog = "ability"; selectedIndex = -1 }, { onAddFromBook(LibraryTarget.ABILITY) },
                { selectedIndex = it; dialog = "ability" }, { i -> onChange(sheet.copy(elementalAbilities = sheet.elementalAbilities.filterIndexed { index, _ -> index != i })) })
            4 -> InventorySection(sheet, { dialog = "item"; selectedIndex = -1 }, { selectedIndex = it; dialog = "item" },
                { i -> onChange(sheet.copy(inventory = sheet.inventory.filterIndexed { index, _ -> index != i })) })
            5 -> FeatureListSection("Complicações", "Modificadores estruturados atualizam PV, PD e Burnout.", sheet.complications,
                { dialog = "complication"; selectedIndex = -1 }, {}, { selectedIndex = it; dialog = "complication" },
                { i -> onChange(sheet.copy(complications = sheet.complications.filterIndexed { index, _ -> index != i })) }, bookAvailable = false)
            6 -> NotesSection(sheet, onChange)
            7 -> CombatSection(sheet, { dialog = "attack"; selectedIndex = -1 }, { selectedIndex = it; dialog = "attack" },
                { i -> onChange(sheet.copy(attacks = sheet.attacks.filterIndexed { index, _ -> index != i })) }) { result = it; playDiceSound(sound) }
            else -> RollerScreen(animations, sound)
        }
    }
    when (dialog) {
        "power", "ability", "complication" -> {
            val entries = when (dialog) { "power" -> sheet.powers; "ability" -> sheet.elementalAbilities; else -> sheet.complications }
            FeatureDialog(when (dialog) { "ability" -> "Habilidade elemental"; "complication" -> "Complicação"; else -> "Poder" }, entries.getOrNull(selectedIndex), { dialog = "" }) { entry ->
                val next = when (dialog) {
                    "power" -> if (selectedIndex < 0) sheet.copy(powers = sheet.powers + entry) else sheet.copy(powers = sheet.powers.updated(selectedIndex, entry))
                    "ability" -> if (selectedIndex < 0) sheet.copy(elementalAbilities = sheet.elementalAbilities + entry) else sheet.copy(elementalAbilities = sheet.elementalAbilities.updated(selectedIndex, entry))
                    else -> if (selectedIndex < 0) sheet.copy(complications = sheet.complications + entry) else sheet.copy(complications = sheet.complications.updated(selectedIndex, entry))
                }
                onChange(next); dialog = ""
            }
        }
        "item" -> InventoryDialog(sheet.inventory.getOrNull(selectedIndex), { dialog = "" }) { item ->
            onChange(if (selectedIndex < 0) sheet.copy(inventory = sheet.inventory + item) else sheet.copy(inventory = sheet.inventory.updated(selectedIndex, item))); dialog = ""
        }
        "attack" -> AttackDialog(sheet.attacks.getOrNull(selectedIndex), { dialog = "" }) { attack ->
            onChange(if (selectedIndex < 0) sheet.copy(attacks = sheet.attacks + attack) else sheet.copy(attacks = sheet.attacks.updated(selectedIndex, attack))); dialog = ""
        }
    }
    if (result.isNotBlank()) AlertDialog(onDismissRequest = { result = "" }, title = { Text("Resultado") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (animations) AnimatedContent(targetState = diceFace, label = "skillDice") { face ->
                Text(if (face == 0) "⚄" else "⚄ $face", style = MaterialTheme.typography.headlineMedium)
            }
            Text(result)
        }
    }, confirmButton = { TextButton(onClick = { result = "" }) { Text("Fechar") } })
}

@Composable
private fun AttributesSection(sheet: CharacterSheet, onChange: (CharacterSheet) -> Unit, onExport: () -> Unit, onPhoto: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember(sheet.photoUri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(sheet.photoUri) {
        bitmap = if (sheet.photoUri.isBlank()) null else withContext(Dispatchers.IO) {
            runCatching { context.contentResolver.openInputStream(Uri.parse(sheet.photoUri))?.use(BitmapFactory::decodeStream) }.getOrNull()
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (bitmap != null) Image(bitmap!!.asImageBitmap(), contentDescription = "Foto de ${sheet.name}", modifier = Modifier.size(62.dp))
            else Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(62.dp)) { Box(contentAlignment = Alignment.Center) { Text("✦") } }
            Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) {
                Text(sheet.name.ifBlank { "Nova ficha" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${sheet.characterClass} · ${sheet.element} · Nível ${sheet.level}")
            }
            OutlinedButton(onClick = onPhoto) { Text("Foto") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusCard("PV", sheet.currentPv, sheet.maxPv(), { onChange(sheet.copy(currentPv = (sheet.currentPv - 1).coerceAtLeast(0))) }, { onChange(sheet.copy(currentPv = (sheet.currentPv + 1).coerceAtMost(sheet.maxPv()))) }, Modifier.weight(1f))
            StatusCard("PD", sheet.currentPd, sheet.maxPd(), { onChange(sheet.copy(currentPd = (sheet.currentPd - 1).coerceAtLeast(0))) }, { onChange(sheet.copy(currentPd = (sheet.currentPd + 1).coerceAtMost(sheet.maxPd()))) }, Modifier.weight(1f))
        }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Identidade", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextInput("Nome", sheet.name, onValue = { onChange(sheet.copy(name = it)) })
            DropdownField("Dom elemental", sheet.element, Element.entries.map { it.label }) { onChange(sheet.copy(element = it, burnout = if (it == Element.FIRE.label) sheet.burnout else 0)) }
            DropdownField("Classe", sheet.characterClass, CLASS_NAMES) { chosen ->
                val updated = sheet.copy(characterClass = chosen); onChange(updated.copy(currentPv = updated.currentPv.coerceAtMost(updated.maxPv()), currentPd = updated.currentPd.coerceAtMost(updated.maxPd())))
            }
            TextInput("Origem", sheet.origin, onValue = { onChange(sheet.copy(origin = it)) })
            TextInput("Caminho / trilha", sheet.path, onValue = { onChange(sheet.copy(path = it)) })
            DropdownField("Nível", sheet.level.toString(), (1..12).map(Int::toString)) { text ->
                val level = text.toIntOrNull()?.coerceIn(1, 12) ?: sheet.level
                val burnout = if (sheet.isFire() && level > sheet.level) (sheet.burnout + level - sheet.level).coerceAtMost(5) else sheet.burnout
                val updated = sheet.copy(level = level, burnout = burnout)
                onChange(updated.copy(currentPv = updated.currentPv.coerceAtMost(updated.maxPv()), currentPd = updated.currentPd.coerceAtMost(updated.maxPd())))
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Atributos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("A ficha preserva os valores iniciais usados nas fórmulas de classe.", style = MaterialTheme.typography.bodySmall)
            Attribute.entries.forEach { attribute -> IntInput(attribute.label, sheet.stat(attribute), -5..20) { value ->
                val updated = sheet.copy(attributes = sheet.attributes + (attribute.name to value), initialAttributes = if (sheet.level == 1) sheet.initialAttributes + (attribute.name to value) else sheet.initialAttributes)
                onChange(updated.copy(currentPv = updated.currentPv.coerceAtMost(updated.maxPv()), currentPd = updated.currentPd.coerceAtMost(updated.maxPd())))
            } }
        } }
        if (sheet.isFire()) Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Burnout do Fogo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Ganha 1 ponto ao subir de nível; registre emoções intensas manualmente. Ao chegar a 5, o livro descreve o despertar.")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${sheet.currentBurnout()}/5", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = { onChange(sheet.copy(burnout = (sheet.burnout - 1).coerceAtLeast(0))) }) { Text("−") }
                Spacer(Modifier.width(6.dp)); Button(onClick = { onChange(sheet.copy(burnout = (sheet.burnout + 1).coerceAtMost(5))) }, enabled = sheet.currentBurnout() < 5) { Text("+ emoção") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (sheet.awakened) "Despertou: +${sheet.awakeningPv} PV / +${sheet.awakeningPd} PD" else "Despertar ainda não registrado", modifier = Modifier.weight(1f))
                Switch(sheet.awakened, enabled = sheet.awakened || sheet.currentBurnout() >= 5, onCheckedChange = { enabled -> if (enabled && !sheet.awakened) {
                    val next = sheet.copy(awakened = true, burnout = 5, awakeningPv = DiceEngine.roll(1, 12).total, awakeningPd = DiceEngine.roll(2, 8).total)
                    onChange(next.copy(currentPv = next.maxPv(), currentPd = next.maxPd()))
                } else if (!enabled) onChange(sheet.copy(awakened = false, awakeningPv = 0, awakeningPd = 0)) })
            }
            if (sheet.currentBurnout() >= 5 && !sheet.awakened) Button(onClick = {
                val next = sheet.copy(awakened = true, awakeningPv = DiceEngine.roll(1, 12).total, awakeningPd = DiceEngine.roll(2, 8).total)
                onChange(next.copy(currentPv = next.maxPv(), currentPd = next.maxPd()))
            }) { Text("Registrar despertar") }
        } }
        OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text("Exportar ficha em arquivo de texto") }
    }
}

@Composable
private fun StatusCard(label: String, value: Int, maximum: Int, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontWeight = FontWeight.Bold); Text("$value / $maximum", style = MaterialTheme.typography.headlineSmall)
        Row { TextButton(onClick = onMinus) { Text("−") }; TextButton(onClick = onPlus) { Text("+") } }
    } }
}


