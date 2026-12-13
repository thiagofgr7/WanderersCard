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

private val SHEET_SECTIONS = listOf("Atributos", "Perícias", "Poderes", "Elementais", "Itens", "Complicações", "Combate", "Dados", "Anotações")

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
        val testTotal = Regex("=\\s*(-?\\d+)").find(result.substringBefore('\n'))?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (!animations) { rolling = false; testTotal?.let { diceFace = it }; return@LaunchedEffect }
        rolling = true
        repeat(8) {
            diceFace = Random.nextInt(1, 21)
            delay(55)
        }
        if (testTotal != null) diceFace = testTotal
        rolling = false
    }
    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = section, edgePadding = 10.dp) {
            SHEET_SECTIONS.forEachIndexed { index, label -> Tab(section == index, { section = index }, text = { Text(label) }) }
        }
        when (section) {
            0 -> AttributesSection(sheet, onChange, onExport, { photoPicker.launch(arrayOf("image/*")) }) { result = it; playDiceSound(sound) }
            1 -> SkillsSection(sheet, onChange) { result = it; playDiceSound(sound) }
            2 -> FeatureListSection("Poderes", "Selecione a categoria para localizar os poderes.", sheet.powers,
                { dialog = "power"; selectedIndex = -1 }, { onAddFromBook(LibraryTarget.POWER) },
                { selectedIndex = it; dialog = "power" }, { i -> onChange(sheet.copy(powers = sheet.powers.filterIndexed { index, _ -> index != i })) },
                categories = listOf("Classe", "Caminho", "Origem", "Andarilho", "Elemental", "Personalizado"),
                entryFilter = { it.category != "Elemental" || elementalMatches(it.element, sheet.element) })
            3 -> FeatureListSection("Habilidades elementais", "Somente habilidades do dom atual aparecem; Natureza desperta pode acessar todas (p. 102).", sheet.elementalAbilities,
                { dialog = "ability"; selectedIndex = -1 }, { onAddFromBook(LibraryTarget.ABILITY) },
                { selectedIndex = it; dialog = "ability" }, { i -> onChange(sheet.copy(elementalAbilities = sheet.elementalAbilities.filterIndexed { index, _ -> index != i })) },
                reduceElementalCost = sheet.awakened,
                categories = listOf("Elemental", "Personalizado"),
                entryFilter = { it.element.isBlank() || elementalMatches(it.element, sheet.element) || (sheet.awakened && Element.fromLabel(sheet.element) == Element.NATURE) })
            4 -> InventorySection(sheet, onChange, { dialog = "item"; selectedIndex = -1 }, { selectedIndex = it; dialog = "item" },
                { i -> onChange(sheet.copy(inventory = sheet.inventory.filterIndexed { index, _ -> index != i })) })
            5 -> FeatureListSection("Complicações", "Modificadores estruturados atualizam PV, PD e Burnout.", sheet.complications,
                { dialog = "complication"; selectedIndex = -1 }, { onAddFromBook(LibraryTarget.COMPLICATION) }, { selectedIndex = it; dialog = "complication" },
                { i -> onChange(sheet.copy(complications = sheet.complications.filterIndexed { index, _ -> index != i })) },
                categories = BookCatalog.complicationCategories + "Personalizado", maxEntries = 2)
            6 -> CombatSection(sheet, { dialog = "attack"; selectedIndex = -1 }, { selectedIndex = it; dialog = "attack" },
                { i -> onChange(sheet.copy(attacks = sheet.attacks.filterIndexed { index, _ -> index != i })) }) { result = it; playDiceSound(sound) }
            7 -> RollerScreen(animations, sound)
            else -> NotesSection(sheet, onChange)
        }
    }
    when (dialog) {
        "power", "ability", "complication" -> {
            val entries = when (dialog) { "power" -> sheet.powers; "ability" -> sheet.elementalAbilities; else -> sheet.complications }
            FeatureDialog(when (dialog) { "ability" -> "Habilidade elemental"; "complication" -> "Complicação"; else -> "Poder" }, entries.getOrNull(selectedIndex), { dialog = "" },
                categories = when (dialog) { "power" -> listOf("Classe", "Caminho", "Origem", "Andarilho", "Elemental", "Personalizado"); "complication" -> BookCatalog.complicationCategories + "Personalizado"; else -> listOf("Elemental", "Personalizado") }) { entry ->
                if (dialog == "complication" && selectedIndex < 0 && sheet.complications.size >= 2) { dialog = ""; return@FeatureDialog }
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
            if (diceFace > 0) Text(if (rolling) "⚄ $diceFace" else "Teste completo: $diceFace", style = MaterialTheme.typography.headlineMedium)
            Text(result)
        }
    }, confirmButton = { TextButton(onClick = { result = "" }) { Text("Fechar") } })
}

private fun elementalMatches(entryElement: String, characterElement: String): Boolean {
    fun normalize(value: String) = when {
        value.contains("relâmpago", true) || value.contains("eletricidade", true) -> "eletricidade"
        else -> value.trim().substringBefore('(').lowercase()
    }
    if (entryElement.contains("múltiplos", true) || entryElement.contains("todos", true)) return true
    return entryElement.split(Regex("[,/;]|\\bou\\b|\\be\\b", RegexOption.IGNORE_CASE))
        .any { normalize(it) == normalize(characterElement) }
}

@Composable
private fun AttributesSection(sheet: CharacterSheet, onChange: (CharacterSheet) -> Unit, onExport: () -> Unit, onPhoto: () -> Unit, onResult: (String) -> Unit) {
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            StatusCard("PV", sheet.currentPv, sheet.maxPv(), { onChange(sheet.copy(currentPv = it)) }, Modifier.weight(1f))
            StatusCard("PD", sheet.currentPd, sheet.maxPd(), { onChange(sheet.copy(currentPd = it)) }, Modifier.weight(1f))
        }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("PD retidos: ${sheet.retainedPd} · Máximo disponível: ${sheet.maxPd()}", fontWeight = FontWeight.SemiBold)
            Text("Reter reduz o PD atual e o máximo. Liberar recupera o máximo retido, mas não o PD atual (p. 105).", style = MaterialTheme.typography.bodySmall)
            IntInput("Total de PD retidos", sheet.retainedPd, 0..(sheet.maxPd() + sheet.retainedPd)) { onChange(setRetained(sheet, it)) }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onChange(changeRetained(sheet, -5)) }, enabled = sheet.retainedPd >= 5) { Text("Liberar 5") }
                OutlinedButton(onClick = { onChange(changeRetained(sheet, -1)) }, enabled = sheet.retainedPd > 0) { Text("Liberar 1") }
                Button(onClick = { onChange(changeRetained(sheet, 1)) }, enabled = sheet.currentPd > 0 && sheet.maxPd() >= 1) { Text("Reter 1") }
                Button(onClick = { onChange(changeRetained(sheet, 5)) }, enabled = sheet.currentPd >= 5 && sheet.maxPd() >= 5) { Text("Reter 5") }
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Defesas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("CA ${sheet.armorClass()} · 10 + DES + bônus de equipamentos/poderes (p. 80).")
            val reflexos = sheet.skills.firstOrNull { it.name == "Reflexos" } ?: SkillState("Reflexos")
            val fortitude = sheet.skills.firstOrNull { it.name == "Fortitude" } ?: SkillState("Fortitude")
            Button(onClick = { onResult(rollDefense(sheet, "Reflexos", reflexos, 1)) }, enabled = reflexos.training > 0, modifier = Modifier.fillMaxWidth()) {
                Text(if (reflexos.training > 0) "Esquivar · CA + teste de Reflexos" else "Esquiva requer Reflexos treinado")
            }
            Button(onClick = { onResult(rollDefense(sheet, "Fortitude", fortitude, 0) + "\nRD adicional: ${sheet.blockRdBonus()}") }, enabled = fortitude.training > 0, modifier = Modifier.fillMaxWidth()) {
                Text(if (fortitude.training > 0) "Bloquear · teste de Fortitude + ${sheet.blockRdBonus()} RD" else "Bloqueio requer Fortitude treinada")
            }
            Text("Reações defensivas custam PA e podem ser usadas uma vez por rodada (p. 16).", style = MaterialTheme.typography.bodySmall)
        } }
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
                    onChange(changed)
                }
            }
            DropdownField("Classe", sheet.characterClass, CLASS_NAMES) { chosen ->
                if (chosen != sheet.characterClass) {
                    val updated = sheet.copy(characterClass = chosen, classTrail = "", powers = sheet.powers.filterNot { it.presetId.startsWith("trail:") })
                    onChange(updated)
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
                onChange(updated)
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Atributos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Atributos vão de 0 a 6. Vigor e Mente contam retroativamente em todos os níveis.", style = MaterialTheme.typography.bodySmall)
            Attribute.entries.forEach { attribute -> IntInput("${attribute.label} (efetivo ${sheet.stat(attribute)})", sheet.attributes[attribute.name] ?: 0, 0..6) { value ->
                val updated = sheet.copy(attributes = sheet.attributes + (attribute.name to value))
                onChange(updated)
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
        onChange(updated)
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
private fun StatusCard(label: String, value: Int, maximum: Int, onValue: (Int) -> Unit, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontWeight = FontWeight.Bold); Text("$value / $maximum", style = MaterialTheme.typography.titleLarge)
        IntInput("Atual", value, 0..999_999, onValue = onValue)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { onValue((value - 5).coerceAtLeast(0)) }) { Text("−5") }
            TextButton(onClick = { onValue((value - 1).coerceAtLeast(0)) }) { Text("−1") }
            TextButton(onClick = { onValue(value + 1) }) { Text("+1") }
            TextButton(onClick = { onValue(value + 5) }) { Text("+5") }
        }
    } }
}

private fun changeRetained(sheet: CharacterSheet, delta: Int): CharacterSheet {
    return setRetained(sheet, sheet.retainedPd + delta)
}

private fun setRetained(sheet: CharacterSheet, requested: Int): CharacterSheet {
    val target = requested.coerceIn(0, minOf(sheet.retainedPd + sheet.currentPd, sheet.maxPd() + sheet.retainedPd))
    val newlyRetained = (target - sheet.retainedPd).coerceAtLeast(0)
    return sheet.copy(retainedPd = target, currentPd = (sheet.currentPd - newlyRetained).coerceAtLeast(0))
}

private fun rollDefense(sheet: CharacterSheet, skillName: String, state: SkillState, extraDice: Int): String {
    val attribute = if (skillName == "Reflexos") Attribute.DES else Attribute.VIG
    val modifierDice = sheet.skillDiceModifier(skillName)
    val diceCount = (state.training + state.bonusDice + extraDice + modifierDice.coerceAtLeast(0)).coerceAtLeast(0)
    val penaltyDiceCount = (-modifierDice).coerceAtLeast(0)
    val dice = if (diceCount == 0) null else DiceEngine.roll(diceCount, 4)
    val penaltyDice = if (penaltyDiceCount == 0) null else DiceEngine.roll(penaltyDiceCount, 4)
    val overloaded = if (skillName == "Reflexos" && sheet.isOverloaded()) 2 else 0
    val powerBonus = sheet.skillFlatModifier(skillName)
    val total = (dice?.total ?: 0) - (penaltyDice?.total ?: 0) + sheet.stat(attribute) + state.flatBonus + powerBonus - overloaded
    val expression = if (skillName == "Reflexos") "Esquiva: CA ${sheet.armorClass()} + teste $total = CA ${sheet.armorClass() + total}" else "Bloqueio: teste $total + RD do equipamento ${sheet.blockRdBonus()} = ${total + sheet.blockRdBonus()} RD adicionada"
    return "$expression\n${dice?.rolls?.joinToString(" + ") ?: "sem dados"}${penaltyDice?.let { " - penalidade d4 ${it.rolls.joinToString("+")}" } ?: ""} + ${attribute.short} ${sheet.stat(attribute)} + bônus ${state.flatBonus + powerBonus} - sobrecarga $overloaded. Requer treino e não usa d20 (p. 16)."
}

