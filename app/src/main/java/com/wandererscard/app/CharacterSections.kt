package com.wandererscard.app

import androidx.compose.foundation.layout.*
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
    val n = skill.training + skill.bonusDice + windBonus
    val d4 = if (n > 0) DiceEngine.roll(n, 4) else null
    val attribute = spec.attributes.firstOrNull() ?: Attribute.FOR
    val untrained = if (spec.trainedOnly && skill.training == 0) 5 else 0
    val overloaded = if (spec.burdenSensitive && sheet.isOverloaded()) 2 else 0
    val total = d20 + (d4?.total ?: 0) + sheet.stat(attribute) + skill.flatBonus - untrained - overloaded
    val outcome = when (d20) { 20 -> "Sucesso crítico"; 1 -> "Falha crítica"; else -> "Total" }
    return "${spec.name}: d20 $d20${d4?.let { " + d4 ${it.rolls.joinToString("+")}" } ?: ""}${if (windBonus > 0) " (inclui +1d4 do despertar do Vento)" else ""} + ${attribute.short} ${sheet.stat(attribute)} + bônus ${skill.flatBonus} - penalidade ${untrained + overloaded} = $total\n$outcome"
}

@Composable
fun FeatureListSection(title: String, subtitle: String, entries: List<FeatureEntry>, onAdd: () -> Unit, onBook: () -> Unit,
                       onEdit: (Int) -> Unit, onDelete: (Int) -> Unit, bookAvailable: Boolean = true, reduceElementalCost: Boolean = false) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Text(subtitle)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAdd, modifier = Modifier.weight(1f)) { Text("+ Criar") }
            if (bookAvailable) OutlinedButton(onClick = onBook, modifier = Modifier.weight(1f)) { Text("Buscar no livro") }
        }
        if (entries.isEmpty()) Text("Nada cadastrado ainda.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        entries.forEachIndexed { i, entry -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(entry.name.ifBlank { "Sem nome" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val effectiveCost = entry.pdCost.takeIf { it > 0 }?.let { cost ->
                if (reduceElementalCost && cost > 1) "$cost PD (desperto: ${cost - 1} PD)" else "$cost PD"
            }
            val meta = listOfNotNull(entry.element.takeIf(String::isNotBlank), entry.cd.takeIf { it > 0 }?.let { "CD $it" }, effectiveCost, entry.actionCost.takeIf { it > 0 }?.let { "$it PA" }, entry.rulePage.takeIf { it > 0 }?.let { "p. $it" }).joinToString(" · ")
            if (meta.isNotBlank()) Text(meta, color = MaterialTheme.colorScheme.primary)
            Text(entry.description, maxLines = 5)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onEdit(i) }) { Text("Editar") }; TextButton(onClick = { onDelete(i) }) { Text("Remover") }
            }
        } } }
    }
}

@Composable
fun InventorySection(sheet: CharacterSheet, onChange: (CharacterSheet) -> Unit, onAdd: () -> Unit, onEdit: (Int) -> Unit, onDelete: (Int) -> Unit) {
    val used = sheet.inventory.sumOf { it.spaces }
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
        Text("Espaços: $used / ${sheet.maxSpaces()}${if (sheet.isOverloaded()) " · Sobrecarregado" else ""}")
        Text("Itens por nível: $levelSummary", color = if (exceedsLevelLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("+ Adicionar item") }
        sheet.inventory.forEachIndexed { i, item -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Nível ${item.level} · ${item.spaces} espaço(s) · ${item.weightKg} kg")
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
        Text("Cadastre a perícia, a CD e o dano. 20 natural causa crítico; multiplicador padrão 2×, p. 40.")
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
    val n = state.training + state.bonusDice + windBonus; val d4 = if (n > 0) DiceEngine.roll(n, 4) else null
    val penalty = (if (spec.trainedOnly && state.training == 0) 5 else 0) + (if (spec.burdenSensitive && sheet.isOverloaded()) 2 else 0)
    val total = d20 + (d4?.total ?: 0) + sheet.stat(attr) + state.flatBonus + attack.bonus - penalty
    val crit = d20 >= attack.critOn; val hit = d20 == 20 || (attack.targetCd <= 0 || total >= attack.targetCd) && d20 != 1
    val damage = if (hit) DiceEngine.rollDamage(attack.damage, if (crit) attack.critMultiplier else 1) else null
    return buildString {
        append("${attack.name}: d20 $d20 + ${d4?.total ?: 0} d4${if (windBonus > 0) " (inclui +1d4 do despertar do Vento)" else ""} + ${attr.short} ${sheet.stat(attr)} + ${attack.bonus} = $total. ")
        if (crit) append("Acerto crítico. "); append(if (hit) "Acertou." else "Errou${if (attack.targetCd > 0) " (CD ${attack.targetCd})" else ""}.")
        if (damage != null) append("\nDano: ${damage.rolls.joinToString("+")} + ${damage.modifier} = ${damage.total} ${attack.damageType}.")
        else if (hit) append("\nExpressão de dano inválida; use formato como 2d6+3.")
    }
}
