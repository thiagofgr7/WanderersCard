package com.wandererscard.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wandererscard.app.domain.*

@Composable
fun SkillsSection(sheet: CharacterSheet, onChange: (CharacterSheet) -> Unit, onResult: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Perícias", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("d20 + atributo + d4 por grau de treino + bônus. Vento desperto recebe +1d4 em Emissão (p. 100). * exige treino; # sofre -2 com sobrecarga.")
        sheet.skills.forEachIndexed { index, skill ->
            val spec = ALL_SKILLS.firstOrNull { it.name == skill.name } ?: return@forEachIndexed
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row {
                    Text("${spec.name} (${spec.attributes.joinToString("/") { it.short }})${if (spec.trainedOnly) " *" else ""}${if (spec.burdenSensitive) " #" else ""}", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = { onResult(rollSkill(sheet, skill, spec)) }) { Text("Rolar") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IntInput("Treino 0–4", skill.training, 0..4, Modifier.weight(1f)) { onChange(sheet.copy(skills = sheet.skills.updated(index, skill.copy(training = it)))) }
                    IntInput("Bônus d4", skill.bonusDice, 0..10, Modifier.weight(1f)) { onChange(sheet.copy(skills = sheet.skills.updated(index, skill.copy(bonusDice = it)))) }
                    IntInput("Bônus +/−", skill.flatBonus, -99..99, Modifier.weight(1f)) { onChange(sheet.copy(skills = sheet.skills.updated(index, skill.copy(flatBonus = it)))) }
                }
            } }
        }
    }
}

private fun rollSkill(sheet: CharacterSheet, skill: SkillState, spec: SkillSpec): String {
    val d20 = DiceEngine.roll(1, 20).total
    val windBonus = if (sheet.awakened && sheet.element == Element.WIND.label && skill.name == "Emissão") 1 else 0
    val modifierDice = sheet.skillDiceModifier(skill.name)
    val positiveDice = (skill.training + skill.bonusDice + windBonus + modifierDice.coerceAtLeast(0)).coerceAtLeast(0)
    val negativeDice = (-modifierDice).coerceAtLeast(0)
    val d4 = if (positiveDice > 0) DiceEngine.roll(positiveDice, 4) else null
    val penaltyD4 = if (negativeDice > 0) DiceEngine.roll(negativeDice, 4) else null
    val attribute = spec.attributes.firstOrNull() ?: Attribute.FOR
    val untrained = if (spec.trainedOnly && skill.training == 0) 5 else 0
    val overloaded = if (spec.burdenSensitive && sheet.isOverloaded()) 2 else 0
    val powerBonus = sheet.skillFlatModifier(skill.name)
    val total = d20 + (d4?.total ?: 0) - (penaltyD4?.total ?: 0) + sheet.stat(attribute) + skill.flatBonus + powerBonus - untrained - overloaded
    val outcome = when (d20) { 20 -> "Sucesso crítico"; 1 -> "Falha crítica"; else -> "Total" }
    return "${spec.name}: d20 $d20${d4?.let { " + d4 ${it.rolls.joinToString("+")}" } ?: ""}${penaltyD4?.let { " - penalidade d4 ${it.rolls.joinToString("+")}" } ?: ""}${if (windBonus > 0) " (inclui +1d4 do despertar do Vento)" else ""} + ${attribute.short} ${sheet.stat(attribute)} + bônus ${skill.flatBonus + powerBonus} - penalidade ${untrained + overloaded} = $total\n$outcome"
}

@Composable
fun FeatureListSection(title: String, subtitle: String, entries: List<FeatureEntry>, onAdd: () -> Unit, onBook: () -> Unit,
                       onEdit: (Int) -> Unit, onDelete: (Int) -> Unit, bookAvailable: Boolean = true, reduceElementalCost: Boolean = false,
                       categories: List<String> = emptyList(), maxEntries: Int = Int.MAX_VALUE,
                       entryFilter: (FeatureEntry) -> Boolean = { true }) {
    var selectedCategory by androidx.compose.runtime.remember(title) { androidx.compose.runtime.mutableStateOf("Todos") }
    val filteredEntries = entries.mapIndexed { index, entry -> index to entry }
        .filter { (_, entry) -> entryFilter(entry) && (selectedCategory == "Todos" || entry.category == selectedCategory || (selectedCategory == "Personalizado" && entry.category.isBlank())) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Text(subtitle)
        if (categories.isNotEmpty()) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (listOf("Todos") + categories).forEach { category ->
                FilterChip(selected = selectedCategory == category, onClick = { selectedCategory = category }, label = { Text(category) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAdd, enabled = entries.size < maxEntries, modifier = Modifier.weight(1f)) { Text(if (entries.size >= maxEntries) "Limite atingido" else "+ Criar") }
            if (bookAvailable) OutlinedButton(onClick = onBook, modifier = Modifier.weight(1f)) { Text("Buscar no livro") }
        }
        if (filteredEntries.isEmpty()) Text(if (entries.isEmpty()) "Nada cadastrado ainda." else "Nenhum item nesta categoria.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        filteredEntries.forEach { (i, entry) -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(entry.name.ifBlank { "Sem nome" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val effectiveCost = entry.pdCost.takeIf { it > 0 }?.let { cost ->
                if (reduceElementalCost && cost > 1) "$cost PD (desperto: ${cost - 1} PD)" else "$cost PD"
            }
            val meta = listOfNotNull(entry.category.takeIf(String::isNotBlank), entry.element.takeIf(String::isNotBlank), entry.featureLevel.takeIf { it > 0 }?.let { "Nível $it" }, entry.cd.takeIf { it > 0 }?.let { "CD $it" }, effectiveCost, entry.actionCost.takeIf { it > 0 }?.let { "Custo de ação: $it PA" }, entry.rulePage.takeIf { it > 0 }?.let { "p. $it" }).joinToString(" · ")
            if (meta.isNotBlank()) Text(meta, color = MaterialTheme.colorScheme.primary)
            listOfNotNull(entry.range.takeIf(String::isNotBlank)?.let { "Alcance: $it" }, entry.affectedTargets.takeIf(String::isNotBlank)?.let { "Alvo: $it" }, entry.area.takeIf(String::isNotBlank)?.let { "Área: $it" }, entry.duration.takeIf(String::isNotBlank)?.let { "Duração: $it" }, entry.resistanceTest.takeIf(String::isNotBlank)?.let { "TR: $it" }).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
            if (entry.description.isNotBlank()) Text(entry.description, maxLines = 6)
            if (entry.appliesAutomatically()) Text("✓ Aplica à ficha automaticamente", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onEdit(i) }) { Text("Editar") }; TextButton(onClick = { onDelete(i) }) { Text("Remover") }
            }
        } } }
    }
}

@Composable
fun InventorySection(sheet: CharacterSheet, onChange: (CharacterSheet) -> Unit, onAdd: () -> Unit, onEdit: (Int) -> Unit, onDelete: (Int) -> Unit) {
    val used = sheet.inventory.sumOf { it.spaces }
    val usedText = if (used % 1.0 == 0.0) used.toInt().toString() else used.toString()
    val levels = listOf(0, 1, 3, 6, 10)
    val levelSummary = levels.joinToString(" · ") { level ->
        val count = sheet.inventory.count { if (level == 0) it.level <= 0 else it.level == level }
        val limit = if (level == 0) "∞" else sheet.itemLimit(level).toString()
        "N$level $count/$limit"
    }
    val exceedsLevelLimit = levels.any { level ->
        level > 0 && sheet.inventory.count { it.level == level } > sheet.itemLimit(level)
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Inventário", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        IntInput("Dinheiro (L$)", sheet.currencyLunaris, 0..99_999_999) { onChange(sheet.copy(currencyLunaris = it)) }
        Text("Espaços: $usedText / ${sheet.maxSpaces()}${if (sheet.isOverloaded()) " · Sobrecarregado" else ""}")
        Text("Itens por nível: $levelSummary", color = if (exceedsLevelLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("+ Adicionar item") }
        sheet.inventory.forEachIndexed { i, item -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val spacesText = if (item.spaces % 1.0 == 0.0) item.spaces.toInt().toString() else item.spaces.toString()
            Text("Nível ${item.level} · $spacesText espaço(s)${item.priceLunaris.takeIf { it > 0 }?.let { " · L\$ $it" }.orEmpty()}${if (item.equipped) " · Equipado" else ""}")
            if (item.builtInOrange) Text("Inclui um encantamento laranja próprio do item especial.", style = MaterialTheme.typography.bodySmall)
            if (item.enchantmentIds.isNotEmpty()) Text("Encantamentos: ${item.enchantmentIds.joinToString()}", style = MaterialTheme.typography.bodySmall)
            Text(item.description)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onEdit(i) }) { Text("Editar") }; TextButton(onClick = { onDelete(i) }) { Text("Remover") }
            }
        } } }
        Text("Espaços máximos = 5 × Força + 5 (Força -1 = 3); tabela de nível conforme livro, p. 38.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun NotesSection(sheet: CharacterSheet, onChange: (CharacterSheet) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Anotações", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        LongText("História", sheet.history) { onChange(sheet.copy(history = it)) }
        LongText("Personalidade", sheet.personality) { onChange(sheet.copy(personality = it)) }
        LongText("Objetivos", sheet.objectives) { onChange(sheet.copy(objectives = it)) }
        LongText("Outras anotações", sheet.notes) { onChange(sheet.copy(notes = it)) }
    }
}

@Composable
fun CombatSection(sheet: CharacterSheet, onAdd: () -> Unit, onEdit: (Int) -> Unit, onDelete: (Int) -> Unit, onResult: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Combate", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("O app mostra o teste e o dano potencial; compare o resultado com a CA do alvo. 20 natural causa crítico; p. 14 e 40.")
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("+ Adicionar ataque") }
        sheet.attacks.forEachIndexed { i, attack -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
            Text(attack.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${attack.skill} · ${attack.damage} ${attack.damageType} · crítico ${attack.critOn}×${attack.critMultiplier}")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = { onResult(rollAttack(sheet, attack)) }) { Text("Atacar") }
                TextButton(onClick = { onEdit(i) }) { Text("Editar") }; TextButton(onClick = { onDelete(i) }) { Text("Remover") }
            }
        } } }
        if (sheet.attacks.isEmpty()) Text("Adicione um ataque para automatizar teste e dano.")
    }
}

private fun rollAttack(sheet: CharacterSheet, attack: AttackEntry): String {
    val state = sheet.skills.firstOrNull { it.name == attack.skill } ?: SkillState(attack.skill)
    val spec = ALL_SKILLS.firstOrNull { it.name == attack.skill } ?: ALL_SKILLS.first { it.name == "Luta" }
    val d20 = DiceEngine.roll(1, 20).total; val attr = spec.attributes.firstOrNull() ?: Attribute.FOR
    val windBonus = if (sheet.awakened && sheet.element == Element.WIND.label && state.name == "Emissão") 1 else 0
    val modifierDice = sheet.skillDiceModifier(state.name)
    val positiveDice = (state.training + state.bonusDice + windBonus + modifierDice.coerceAtLeast(0)).coerceAtLeast(0)
    val negativeDice = (-modifierDice).coerceAtLeast(0)
    val d4 = if (positiveDice > 0) DiceEngine.roll(positiveDice, 4) else null
    val penaltyD4 = if (negativeDice > 0) DiceEngine.roll(negativeDice, 4) else null
    val penalty = (if (spec.trainedOnly && state.training == 0) 5 else 0) + (if (spec.burdenSensitive && sheet.isOverloaded()) 2 else 0)
    val powerBonus = sheet.skillFlatModifier(state.name)
    val total = d20 + (d4?.total ?: 0) - (penaltyD4?.total ?: 0) + sheet.stat(attr) + state.flatBonus + powerBonus + attack.bonus - penalty
    val crit = d20 >= attack.critOn
    val damage = if (d20 != 1) DiceEngine.rollDamage(attack.damage, if (crit) attack.critMultiplier else 1) else null
    return buildString {
        append("${attack.name}: d20 $d20 + ${d4?.total ?: 0} d4${penaltyD4?.let { " - penalidade d4 ${it.total}" } ?: ""}${if (windBonus > 0) " (inclui +1d4 do despertar do Vento)" else ""} + ${attr.short} ${sheet.stat(attr)} + bônus ${state.flatBonus + powerBonus + attack.bonus} = $total. ")
        if (crit) append("Acerto crítico; multiplique os dados de dano conforme a arma. ")
        append(if (d20 == 1) "Falha crítica." else "Compare o teste com a CA do alvo.")
        if (damage != null) append("\nDano potencial: ${damage.rolls.joinToString("+")} + ${damage.modifier} = ${damage.total} ${attack.damageType}.")
        else if (d20 != 1) append("\nExpressão de dano inválida; use formato como 2d6+3.")
    }
}

private fun FeatureEntry.appliesAutomatically(): Boolean = pvBonus != 0 || pdBonus != 0 || burnoutBonus != 0 || pvPerLevelBonus != 0 || pdPerLevelBonus != 0 || pdPerOddLevelBonus != 0 || caBonus != 0 || usesIntForInventory || attributeModifiers.isNotEmpty() || skillDiceModifiers.isNotEmpty() || skillFlatModifiers.isNotEmpty()
