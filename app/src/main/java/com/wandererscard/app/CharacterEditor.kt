package com.wandererscard.app

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wandererscard.app.domain.*
import kotlinx.coroutines.delay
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
    var rolling by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let {
        runCatching { context.contentResolver.takePersistableUriPermission(it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        onChange(sheet.copy(photoUri = it.toString()))
    } }
    LaunchedEffect(result, animations) {
        if (result.isBlank()) { rolling = false; return@LaunchedEffect }
        val actualD20 = Regex("d20\\s+(\\d+)").find(result)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (!animations) { rolling = false; actualD20?.let { diceFace = it }; return@LaunchedEffect }
        rolling = true
        repeat(8) {
            diceFace = Random.nextInt(1, 21)
            delay(55)
        }
        if (actualD20 != null) diceFace = actualD20
        rolling = false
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
                { selectedIndex = it; dialog = "ability" }, { i -> onChange(sheet.copy(elementalAbilities = sheet.elementalAbilities.filterIndexed { index, _ -> index != i })) },
                reduceElementalCost = sheet.awakened)
            4 -> InventorySection(sheet, onChange, { dialog = "item"; selectedIndex = -1 }, { selectedIndex = it; dialog = "item" },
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
            if (diceFace > 0) Text(if (rolling) "⚄ $diceFace" else "Dado: $diceFace", style = MaterialTheme.typography.headlineMedium)
            Text(result)
        }
    }, confirmButton = { TextButton(onClick = { result = "" }) { Text("Fechar") } })
}

@Composable
private fun AttributesSection(sheet: CharacterSheet, onChange: (CharacterSheet) -> Unit, onExport: () -> Unit, onPhoto: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CharacterAvatar(sheet.photoUri, sheet.name, 62.dp)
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
            DropdownField("Dom elemental", sheet.element, Element.entries.map { it.label }) { chosen ->
                if (chosen != sheet.element) {
                    val base = sheet.copy(
                        element = chosen, burnout = 0, awakened = false, awakeningPv = 0, awakeningPd = 0,
                        awakeningEmotion = "", windBonusSkill = "",
                        powers = sheet.powers.filterNot { it.presetId.startsWith("awakening:") }
                    )
                    val changed = if (Element.fromLabel(chosen) == Element.WATER) base.registerAwakening() else base
                    onChange(changed.copy(currentPv = changed.currentPv.coerceAtMost(changed.maxPv()), currentPd = changed.currentPd.coerceAtMost(changed.maxPd())))
                }
            }
            DropdownField("Classe", sheet.characterClass, CLASS_NAMES) { chosen ->
                if (chosen != sheet.characterClass) {
                    val updated = sheet.copy(characterClass = chosen, classTrail = "", powers = sheet.powers.filterNot { it.presetId.startsWith("trail:") })
                    onChange(updated.copy(currentPv = updated.currentPv.coerceAtMost(updated.maxPv()), currentPd = updated.currentPd.coerceAtMost(updated.maxPd())))
                }
            }
            val originNames = remember(sheet.origin) { (listOf("—") + BookCatalog.origins.map { it.name } + listOf(sheet.origin).filter { it.isNotBlank() }).distinct() }
            DropdownField("Origem", sheet.origin.ifBlank { "—" }, originNames) { chosen ->
                val preset = BookCatalog.origins.firstOrNull { it.name == chosen }
                val feature = preset?.let { BookCatalog.originPower(context, it) }
                val powers = sheet.powers.filterNot { it.presetId.startsWith("origin:") } + listOfNotNull(feature)
                onChange(sheet.copy(origin = chosen.takeUnless { it == "—" }.orEmpty(), powers = powers))
            }
            val pathNames = remember(sheet.path) { (listOf("—") + BookCatalog.paths.map { it.name } + listOf(sheet.path).filter { it.isNotBlank() }).distinct() }
            DropdownField("Caminho elemental", sheet.path.ifBlank { "—" }, pathNames) { chosen ->
                val preset = BookCatalog.paths.firstOrNull { it.name == chosen }
                val feature = preset?.let { BookCatalog.pathPower(context, it) }
                val powers = sheet.powers.filterNot { it.presetId.startsWith("path:") } + listOfNotNull(feature)
                onChange(sheet.copy(path = chosen.takeUnless { it == "—" }.orEmpty(), powers = powers))
            }
            val classTrails = remember(sheet.characterClass, sheet.classTrail) {
                (listOf("—") + BookCatalog.classTrails.filter { it.characterClass == sheet.characterClass }.map { it.name } + listOf(sheet.classTrail).filter { it.isNotBlank() }).distinct()
            }
            DropdownField("Trilha de ${sheet.characterClass}", sheet.classTrail.ifBlank { "—" }, classTrails) { chosen ->
                val preset = BookCatalog.classTrails.firstOrNull { it.characterClass == sheet.characterClass && it.name == chosen }
                val features = preset?.let { BookCatalog.trailFeatures(context, it, sheet.level) }.orEmpty()
                val powers = sheet.powers.filterNot { it.presetId.startsWith("trail:") } + features
                onChange(sheet.copy(classTrail = chosen.takeUnless { it == "—" }.orEmpty(), powers = powers))
            }
            DropdownField("Nível", sheet.level.toString(), (1..12).map(Int::toString)) { text ->
                val level = text.toIntOrNull()?.coerceIn(1, 12) ?: sheet.level
                val burnout = if (sheet.isFire() && level > sheet.level) (sheet.burnout + level - sheet.level).coerceAtMost(5) else sheet.burnout
                val trail = BookCatalog.classTrails.firstOrNull { it.characterClass == sheet.characterClass && it.name == sheet.classTrail }
                val trailFeatures = trail?.let { BookCatalog.trailFeatures(context, it, level) }.orEmpty()
                val updated = sheet.copy(
                    level = level,
                    burnout = burnout,
                    powers = sheet.powers.filterNot { it.presetId.startsWith("trail:") } + trailFeatures
                )
                onChange(updated.copy(currentPv = updated.currentPv.coerceAtMost(updated.maxPv()), currentPd = updated.currentPd.coerceAtMost(updated.maxPd())))
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Atributos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Atributos vão de 0 a 6. Vigor e Mente contam retroativamente em todos os níveis.", style = MaterialTheme.typography.bodySmall)
            Attribute.entries.forEach { attribute -> IntInput(attribute.label, sheet.stat(attribute), 0..6) { value ->
                val updated = sheet.copy(attributes = sheet.attributes + (attribute.name to value))
                onChange(updated.copy(currentPv = updated.currentPv.coerceAtMost(updated.maxPv()), currentPd = updated.currentPd.coerceAtMost(updated.maxPd())))
            } }
        } }
        ElementalAwakeningSection(sheet, onChange)
        OutlinedButton(onClick = onExport, modifier = Modifier.fillMaxWidth()) { Text("Exportar ficha em arquivo de texto") }
    }
}

@Composable
private fun ElementalAwakeningSection(sheet: CharacterSheet, onChange: (CharacterSheet) -> Unit) {
    val element = Element.fromLabel(sheet.element)
    val allElements = Element.entries.filterNot { it == element }
    LaunchedEffect(sheet.awakened, sheet.awakeningEmotion, element, sheet.awakeningPv, sheet.awakeningPd, sheet.powers) {
        val expectedId = "awakening:${element.name.lowercase()}"
        val canAddFeature = sheet.awakened && element != Element.WIND &&
            (element != Element.FIRE || sheet.awakeningEmotion in FIRE_AWAKENING_EMOTIONS)
        if (canAddFeature && sheet.powers.none { it.presetId == expectedId }) {
            val updated = sheet.registerAwakening()
            if (updated != sheet) onChange(updated)
        }
    }
    fun updateResonance(value: String, selected: Boolean) {
        val resonances = sheet.resonantElements.toMutableSet()
        if (selected) resonances.add(value) else resonances.remove(value)
        onChange(sheet.copy(resonantElements = resonances.toList()))
    }
    fun changeAwakened(enabled: Boolean, emotion: String = sheet.awakeningEmotion) {
        val updated = if (enabled) sheet.copy(awakeningEmotion = emotion).registerAwakening(emotion) else sheet.removeAwakening()
        onChange(updated.copy(currentPv = updated.currentPv.coerceAtMost(updated.maxPv()), currentPd = updated.currentPd.coerceAtMost(updated.maxPd())))
    }
    val domainSkills = sheet.skills.filter { it.name in DOMAIN_SKILLS }
    val electricityReady = sheet.stat(Attribute.DOM) >= 5 && domainSkills.any { it.training >= 4 }
    val windReady = Element.WATER.label in sheet.resonantElements
    val natureReady = allElements.all { it.label in sheet.resonantElements } && sheet.natureSubdomain.isNotBlank()

    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Despertar elemental", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        when (element) {
            Element.FIRE -> {
                Text("Fogo · ao chegar a 5 de Burnout, após subir de nível ou sentir uma emoção negativa intensa (p. 94).")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${sheet.currentBurnout()}/5 Burnout", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = { onChange(sheet.copy(burnout = (sheet.burnout - 1).coerceAtLeast(0))) }, enabled = sheet.currentBurnout() > 0) { Text("−") }
                    Button(onClick = { onChange(sheet.copy(burnout = (sheet.burnout + 1).coerceAtMost(5))) }, enabled = sheet.currentBurnout() < 5) { Text("+ emoção") }
                }
                DropdownField("Emoção do despertar", sheet.awakeningEmotion.ifBlank { "Escolher" }, listOf("Escolher") + FIRE_AWAKENING_EMOTIONS) { choice ->
                    val emotion = choice.takeUnless { it == "Escolher" }.orEmpty()
                    val updated = sheet.copy(awakeningEmotion = emotion)
                    onChange(if (sheet.awakened && emotion in FIRE_AWAKENING_EMOTIONS) updated.registerAwakening(emotion) else updated)
                }
                if (!sheet.awakened) Button(onClick = { changeAwakened(true) }, enabled = sheet.currentBurnout() >= 5 && sheet.awakeningEmotion in FIRE_AWAKENING_EMOTIONS) { Text("Registrar despertar") }
            }
            Element.WATER -> Text("Água · o livro considera personagens deste dom despertos desde o início, salvo se preferirem não despertar. O gatilho narrativo é se afogar (p. 96).")
            Element.ELECTRICITY -> {
                Text("Eletricidade · requer Dom 5 e treinamento expert (grau 4) em uma perícia de dom (p. 98).")
                Text("Dom ${sheet.stat(Attribute.DOM)}/5 · perícia de dom expert: ${if (domainSkills.any { it.training >= 4 }) "sim" else "não"}")
            }
            Element.WIND -> {
                Text("Vento · desperta ao obter ressonância com o dom da água (p. 100).")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = windReady, onCheckedChange = { updateResonance(Element.WATER.label, it) })
                    Text("Já obteve ressonância com Água")
                }
                if (sheet.awakened) DropdownField("Perícia de dom escolhida", sheet.windBonusSkill.ifBlank { "Escolher" }, listOf("Escolher") + DOMAIN_SKILLS) { choice ->
                    onChange(sheet.copy(windBonusSkill = choice.takeUnless { it == "Escolher" }.orEmpty()))
                }
            }
            Element.NATURE -> {
                Text("Natureza · escolha um subdom e registre ressonância com os outros quatro dons antes do despertar (p. 102).")
                DropdownField("Subdom da Natureza", sheet.natureSubdomain.ifBlank { "Escolher" }, listOf("Escolher", "Geólogo", "Botânico")) { choice ->
                    onChange(sheet.copy(natureSubdomain = choice.takeUnless { it == "Escolher" }.orEmpty()))
                }
                allElements.forEach { other ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = other.label in sheet.resonantElements, onCheckedChange = { updateResonance(other.label, it) })
                        Text("Ressonância com ${other.label}")
                    }
                }
            }
        }
        if (element == Element.ELECTRICITY && !sheet.awakened) Button(onClick = { changeAwakened(true) }, enabled = electricityReady) { Text("Registrar despertar") }
        if (element == Element.WIND && !sheet.awakened) Button(onClick = { changeAwakened(true) }, enabled = windReady) { Text("Registrar despertar") }
        if (element == Element.NATURE && !sheet.awakened) Button(onClick = { changeAwakened(true) }, enabled = natureReady) { Text("Registrar despertar") }
        if (element == Element.WATER) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (sheet.awakened) "Desperto: +${sheet.awakeningPv} PV / +${sheet.awakeningPd} PD" else "Registrar despertar da água", Modifier.weight(1f))
                Switch(checked = sheet.awakened, onCheckedChange = { changeAwakened(it) })
            }
        }
        if (sheet.awakened) {
            Text("Desperto: +${sheet.awakeningPv} PV / +${sheet.awakeningPd} PD máximos · habilidades elementais custam 1 PD a menos (mínimo 1).", style = MaterialTheme.typography.bodySmall)
            if (element != Element.WATER) OutlinedButton(onClick = { changeAwakened(false) }) { Text("Desativar despertar") }
            if (element == Element.WIND) Text("O livro não define o grau da perícia adicional de dom; a escolha fica anotada sem alterar treino. (p. 100)", style = MaterialTheme.typography.bodySmall)
        }
    } }
}

@Composable
private fun StatusCard(label: String, value: Int, maximum: Int, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontWeight = FontWeight.Bold); Text("$value / $maximum", style = MaterialTheme.typography.headlineSmall)
        Row { TextButton(onClick = onMinus) { Text("−") }; TextButton(onClick = onPlus) { Text("+") } }
    } }
}

