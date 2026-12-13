package com.wandererscard.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wandererscard.app.domain.AttackEntry
import com.wandererscard.app.domain.FeatureEntry
import com.wandererscard.app.domain.InventoryEntry
import com.wandererscard.app.domain.ALL_SKILLS

@Composable
fun FeatureDialog(title: String, initial: FeatureEntry?, onDismiss: () -> Unit, onSave: (FeatureEntry) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var element by remember { mutableStateOf(initial?.element ?: "") }
    var source by remember { mutableStateOf(initial?.source ?: "") }
    var page by remember { mutableStateOf(initial?.rulePage?.takeIf { it > 0 }?.toString() ?: "") }
    var cd by remember { mutableStateOf(initial?.cd?.takeIf { it > 0 }?.toString() ?: "") }
    var pdCost by remember { mutableStateOf((initial?.pdCost ?: 0).toString()) }
    var paCost by remember { mutableStateOf((initial?.actionCost ?: 0).toString()) }
    var pvBonus by remember { mutableStateOf((initial?.pvBonus ?: 0).toString()) }
    var pdBonus by remember { mutableStateOf((initial?.pdBonus ?: 0).toString()) }
    var burnoutBonus by remember { mutableStateOf((initial?.burnoutBonus ?: 0).toString()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column(Modifier.heightIn(max = 500.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInput("Nome", name, onValue = { name = it })
            LongText("Descrição / efeito", description, 3) { description = it }
            TextInput("Elemento", element, onValue = { element = it })
            TextInput("Origem: classe, caminho, andarilho...", source, onValue = { source = it })
            NumberInput("Página do livro", page, { page = it }, 0..144)
            NumberInput("CD", cd, { cd = it }, 0..99)
            NumberInput("Custo PD", pdCost, { pdCost = it }, 0..99)
            NumberInput("Custo PA", paCost, { paCost = it }, 0..99)
            Text("Bônus fixos usados nos cálculos de status")
            NumberInput("Bônus de PV", pvBonus, { pvBonus = it }, -999..999)
            NumberInput("Bônus de PD", pdBonus, { pdBonus = it }, -999..999)
            NumberInput("Bônus de Burnout", burnoutBonus, { burnoutBonus = it }, -99..99)
        }
    }, confirmButton = { TextButton(onClick = {
        if (name.isNotBlank()) onSave(FeatureEntry(name.trim(), description.trim(), element.trim(), source.trim(), page.toIntOrNull() ?: 0,
            cd.toIntOrNull() ?: 0, pdCost.toIntOrNull() ?: 0, paCost.toIntOrNull() ?: 0, pvBonus.toIntOrNull() ?: 0,
            pdBonus.toIntOrNull() ?: 0, burnoutBonus.toIntOrNull() ?: 0, initial?.presetId.orEmpty()))
    }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
fun InventoryDialog(initial: InventoryEntry?, onDismiss: () -> Unit, onSave: (InventoryEntry) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var level by remember { mutableStateOf((initial?.level ?: 0).toString()) }
    var spaces by remember { mutableStateOf((initial?.spaces ?: 1).toString()) }
    var weight by remember { mutableStateOf((initial?.weightKg ?: 0.0).toString()) }
    var pv by remember { mutableStateOf((initial?.pvBonus ?: 0).toString()) }
    var pd by remember { mutableStateOf((initial?.pdBonus ?: 0).toString()) }
    var burnout by remember { mutableStateOf((initial?.burnoutBonus ?: 0).toString()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Novo item" else "Editar item") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInput("Nome", name, onValue = { name = it }); LongText("Descrição", description, 2) { description = it }
            NumberInput("Nível (0, 1, 3, 6, 10 ou negativo)", level, { level = it }, -10..10)
            NumberInput("Espaços", spaces, { spaces = it }, 0..999)
            TextInput("Peso em kg", weight, onValue = { input -> weight = input.filter { it.isDigit() || it == '.' || it == ',' } })
            NumberInput("Bônus de PV", pv, { pv = it }, -999..999); NumberInput("Bônus de PD", pd, { pd = it }, -999..999)
            NumberInput("Bônus de Burnout", burnout, { burnout = it }, -99..99)
        }
    }, confirmButton = { TextButton(onClick = {
        if (name.isNotBlank()) onSave(InventoryEntry(name.trim(), description.trim(), level.toIntOrNull() ?: 0, spaces.toIntOrNull() ?: 1,
            weight.replace(',', '.').toDoubleOrNull() ?: 0.0, pv.toIntOrNull() ?: 0, pd.toIntOrNull() ?: 0, burnout.toIntOrNull() ?: 0))
    }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
fun AttackDialog(initial: AttackEntry?, onDismiss: () -> Unit, onSave: (AttackEntry) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var skill by remember { mutableStateOf(initial?.skill ?: "Luta") }
    var damage by remember { mutableStateOf(initial?.damage ?: "1d6") }
    var damageType by remember { mutableStateOf(initial?.damageType ?: "Impacto") }
    var targetCd by remember { mutableStateOf((initial?.targetCd ?: 0).toString()) }
    var critOn by remember { mutableStateOf((initial?.critOn ?: 20).toString()) }
    var multiplier by remember { mutableStateOf((initial?.critMultiplier ?: 2).toString()) }
    var bonus by remember { mutableStateOf((initial?.bonus ?: 0).toString()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Novo ataque" else "Editar ataque") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInput("Nome", name, onValue = { name = it })
            DropdownField("Perícia", skill, ALL_SKILLS.map { it.name }) { skill = it }
            TextInput("Dano (ex.: 2d6+3)", damage, onValue = { damage = it })
            TextInput("Tipo de dano", damageType, onValue = { damageType = it })
            NumberInput("CD do alvo (0 = sem CD)", targetCd, { targetCd = it }, 0..99)
            NumberInput("Crítico em d20", critOn, { critOn = it }, 2..20)
            NumberInput("Multiplicador", multiplier, { multiplier = it }, 2..10)
            NumberInput("Bônus de ataque", bonus, { bonus = it }, -99..99)
        }
    }, confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onSave(AttackEntry(name.trim(), skill, damage.trim(), damageType.trim(), critOn.toIntOrNull() ?: 20, multiplier.toIntOrNull() ?: 2, bonus.toIntOrNull() ?: 0, targetCd.toIntOrNull() ?: 0)) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
