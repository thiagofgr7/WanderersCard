package com.wandererscard.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wandererscard.app.domain.ALL_SKILLS
import com.wandererscard.app.domain.AttackEntry
import com.wandererscard.app.domain.Attribute
import com.wandererscard.app.domain.Element
import com.wandererscard.app.domain.FeatureEntry
import com.wandererscard.app.domain.InventoryEntry

@Composable
fun FeatureDialog(
    title: String,
    initial: FeatureEntry?,
    onDismiss: () -> Unit,
    categories: List<String> = emptyList(),
    onSave: (FeatureEntry) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var element by remember { mutableStateOf(initial?.element ?: "") }
    var source by remember { mutableStateOf(initial?.source ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: categories.firstOrNull().orEmpty()) }
    var page by remember { mutableStateOf(initial?.rulePage?.takeIf { it > 0 }?.toString() ?: "") }
    var cd by remember { mutableStateOf(initial?.cd?.takeIf { it > 0 }?.toString() ?: "") }
    var pdCost by remember { mutableStateOf((initial?.pdCost ?: 0).toString()) }
    var paCost by remember { mutableStateOf((initial?.actionCost ?: 0).toString()) }
    var range by remember { mutableStateOf(initial?.range ?: "") }
    var targets by remember { mutableStateOf(initial?.affectedTargets ?: "") }
    var duration by remember { mutableStateOf(initial?.duration ?: "") }
    var resistance by remember { mutableStateOf(initial?.resistanceTest ?: "") }
    var area by remember { mutableStateOf(initial?.area ?: "") }
    var featureLevel by remember { mutableStateOf((initial?.featureLevel ?: 0).toString()) }
    var pvBonus by remember { mutableStateOf((initial?.pvBonus ?: 0).toString()) }
    var pdBonus by remember { mutableStateOf((initial?.pdBonus ?: 0).toString()) }
    var pvPerLevel by remember { mutableStateOf((initial?.pvPerLevelBonus ?: 0).toString()) }
    var pdPerLevel by remember { mutableStateOf((initial?.pdPerLevelBonus ?: 0).toString()) }
    var pdPerOddLevel by remember { mutableStateOf((initial?.pdPerOddLevelBonus ?: 0).toString()) }
    var caBonus by remember { mutableStateOf((initial?.caBonus ?: 0).toString()) }
    var usesIntForInventory by remember { mutableStateOf(initial?.usesIntForInventory ?: false) }
    var burnoutBonus by remember { mutableStateOf((initial?.burnoutBonus ?: 0).toString()) }
    var selectedAttribute by remember { mutableStateOf(initial?.attributeModifiers?.keys?.firstOrNull()?.let { Attribute.valueOf(it).label } ?: "—") }
    var attributeModifier by remember { mutableStateOf(initial?.attributeModifiers?.values?.firstOrNull()?.toString() ?: "0") }
    var selectedSkill by remember { mutableStateOf(initial?.skillDiceModifiers?.keys?.firstOrNull() ?: "—") }
    var skillModifier by remember { mutableStateOf(initial?.skillDiceModifiers?.values?.firstOrNull()?.toString() ?: "0") }
    var selectedFlatSkill by remember { mutableStateOf(initial?.skillFlatModifiers?.keys?.firstOrNull() ?: "—") }
    var flatSkillModifier by remember { mutableStateOf(initial?.skillFlatModifiers?.values?.firstOrNull()?.toString() ?: "0") }

    AlertDialog(onDismissRequest = onDismiss, title = { Text(title) }, text = {
        Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInput("Nome", name, onValue = { name = it })
            LongText("Descrição / efeito", description, 3) { description = it }
            if (categories.isNotEmpty()) DropdownField("Categoria", category.ifBlank { categories.first() }, categories) { category = it }
            TextInput("Elemento (em branco = geral)", element, onValue = { element = it })
            TextInput("Origem / fonte", source, onValue = { source = it })
            NumberInput("Página do livro", page, { page = it }, 0..144)
            NumberInput("Nível do poder", featureLevel, { featureLevel = it }, 0..12)
            NumberInput("CD", cd, { cd = it }, 0..99)
            NumberInput("Custo em PD", pdCost, { pdCost = it }, 0..99)
            NumberInput("Custo de ação (PA)", paCost, { paCost = it }, 0..99)
            Text("Metadados da habilidade elemental")
            TextInput("Alcance", range, onValue = { range = it })
            TextInput("Alvo", targets, onValue = { targets = it })
            TextInput("Área", area, onValue = { area = it })
            TextInput("Duração", duration, onValue = { duration = it })
            TextInput("Teste de resistência (TR)", resistance, onValue = { resistance = it })
            Text("Efeitos automáticos na ficha")
            NumberInput("Bônus fixo de PV", pvBonus, { pvBonus = it }, -999..999)
            NumberInput("Bônus fixo de PD", pdBonus, { pdBonus = it }, -999..999)
            NumberInput("PV por nível", pvPerLevel, { pvPerLevel = it }, -99..99)
            NumberInput("PD por nível", pdPerLevel, { pdPerLevel = it }, -99..99)
            NumberInput("PD por nível ímpar", pdPerOddLevel, { pdPerOddLevel = it }, -99..99)
            NumberInput("Bônus de CA", caBonus, { caBonus = it }, -99..99)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = usesIntForInventory, onCheckedChange = { usesIntForInventory = it })
                Text("Usa Inteligência no limite de espaços")
            }
            NumberInput("Bônus de Burnout", burnoutBonus, { burnoutBonus = it }, -99..99)
            DropdownField("Atributo modificado", selectedAttribute, listOf("—") + Attribute.entries.map { it.label }) { selectedAttribute = it }
            NumberInput("Modificador do atributo", attributeModifier, { attributeModifier = it }, -6..6)
            DropdownField("Perícia modificada", selectedSkill, listOf("—") + ALL_SKILLS.map { it.name }) { selectedSkill = it }
            NumberInput("Modificador de dados d4", skillModifier, { skillModifier = it }, -10..10)
            DropdownField("Perícia com bônus numérico", selectedFlatSkill, listOf("—") + ALL_SKILLS.map { it.name }) { selectedFlatSkill = it }
            NumberInput("Bônus numérico na perícia", flatSkillModifier, { flatSkillModifier = it }, -99..99)
        }
    }, confirmButton = { TextButton(onClick = {
        if (name.isNotBlank()) {
            val attributes = initial?.attributeModifiers.orEmpty().toMutableMap()
            Attribute.entries.firstOrNull { it.label == selectedAttribute }?.let { attr ->
                attributeModifier.toIntOrNull()?.takeIf { it != 0 }?.let { attributes[attr.name] = it } ?: attributes.remove(attr.name)
            }
            val skills = initial?.skillDiceModifiers.orEmpty().toMutableMap()
            if (selectedSkill != "—") skillModifier.toIntOrNull()?.takeIf { it != 0 }?.let { skills[selectedSkill] = it } ?: skills.remove(selectedSkill)
            val flatSkills = initial?.skillFlatModifiers.orEmpty().toMutableMap()
            if (selectedFlatSkill != "—") flatSkillModifier.toIntOrNull()?.takeIf { it != 0 }?.let { flatSkills[selectedFlatSkill] = it } ?: flatSkills.remove(selectedFlatSkill)
            onSave(FeatureEntry(
                name = name.trim(), description = description.trim(), element = element.trim(), source = source.trim(),
                rulePage = page.toIntOrNull() ?: 0, cd = cd.toIntOrNull() ?: 0, pdCost = pdCost.toIntOrNull() ?: 0,
                actionCost = paCost.toIntOrNull() ?: 0, pvBonus = pvBonus.toIntOrNull() ?: 0, pdBonus = pdBonus.toIntOrNull() ?: 0,
                burnoutBonus = burnoutBonus.toIntOrNull() ?: 0, presetId = initial?.presetId.orEmpty(), category = category,
                range = range.trim(), affectedTargets = targets.trim(), duration = duration.trim(), resistanceTest = resistance.trim(),
                area = area.trim(), featureLevel = featureLevel.toIntOrNull() ?: 0,
                pvPerLevelBonus = pvPerLevel.toIntOrNull() ?: 0, pdPerLevelBonus = pdPerLevel.toIntOrNull() ?: 0,
                pdPerOddLevelBonus = pdPerOddLevel.toIntOrNull() ?: 0, caBonus = caBonus.toIntOrNull() ?: 0,
                usesIntForInventory = usesIntForInventory, attributeModifiers = attributes, skillDiceModifiers = skills, skillFlatModifiers = flatSkills
            ))
        }
    }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}

@Composable
fun InventoryDialog(initial: InventoryEntry?, onDismiss: () -> Unit, onSave: (InventoryEntry) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var level by remember { mutableStateOf((initial?.baseLevel ?: initial?.level ?: 0).toString()) }
    var spaces by remember { mutableStateOf((initial?.spaces ?: 1.0).toString()) }
    var itemCategory by remember { mutableStateOf(initial?.itemCategory ?: "Personalizado") }
    var selectedPreset by remember { mutableStateOf(EquipmentCatalog.items.firstOrNull { it.name == initial?.name }?.id ?: "") }
    var price by remember { mutableStateOf(((initial?.priceLunaris ?: 0) - initial?.enchantmentIds.orEmpty().mapNotNull(EquipmentCatalog::findEnchantment).sumOf { it.price }).coerceAtLeast(0).toString()) }
    var sourcePage by remember { mutableIntStateOf(initial?.sourcePage ?: 0) }
    var equipped by remember { mutableStateOf(initial?.equipped ?: false) }
    var specialItem by remember { mutableStateOf(initial?.specialItem ?: false) }
    var builtInOrange by remember { mutableStateOf(initial?.builtInOrange ?: false) }
    var itemCapacity by remember { mutableIntStateOf(initial?.spaceCapacityBonus ?: 0) }
    var selectedEnchantments by remember { mutableStateOf(initial?.enchantmentIds.orEmpty()) }
    var baseCa by remember(initial) { mutableIntStateOf((initial?.caBonus ?: 0) - initial?.enchantmentIds.orEmpty().mapNotNull(EquipmentCatalog::findEnchantment).sumOf { it.caBonus }) }
    var baseBlock by remember(initial) { mutableIntStateOf((initial?.blockRdBonus ?: 0) - initial?.enchantmentIds.orEmpty().mapNotNull(EquipmentCatalog::findEnchantment).sumOf { it.blockRdBonus }) }
    var showEnchantPicker by remember { mutableStateOf(false) }
    var enchantColor by remember { mutableStateOf("Verde") }
    var pv by remember { mutableStateOf((initial?.pvBonus ?: 0).toString()) }
    var pd by remember { mutableStateOf((initial?.pdBonus ?: 0).toString()) }
    var burnout by remember { mutableStateOf((initial?.burnoutBonus ?: 0).toString()) }

    val categories = listOf("Personalizado") + EquipmentCatalog.items.map { it.category }.distinct()
    val visibleItems = EquipmentCatalog.items.filter { itemCategory == "Personalizado" || it.category == itemCategory }
    val selectedItems = selectedEnchantments.mapNotNull(EquipmentCatalog::findEnchantment)
    val basePreset = EquipmentCatalog.findItem(selectedPreset)

    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Novo item" else "Editar item") }, text = {
        Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownField("Categoria do catálogo", itemCategory, categories) {
                itemCategory = it; selectedPreset = ""; selectedEnchantments = emptyList()
                sourcePage = 0; baseCa = 0; baseBlock = 0; itemCapacity = 0; equipped = false; specialItem = false; builtInOrange = false
            }
            if (visibleItems.isNotEmpty()) DropdownField("Preset do livro", basePreset?.name ?: "Escolher item", listOf("— Criar do zero —") + visibleItems.map { it.name }) { chosen ->
                val preset = EquipmentCatalog.items.firstOrNull { it.name == chosen && (itemCategory == "Personalizado" || it.category == itemCategory) }
                if (preset == null) {
                    selectedPreset = ""; itemCategory = "Personalizado"; selectedEnchantments = emptyList()
                    name = ""; description = ""; level = "0"; spaces = "1"; price = "0"
                    sourcePage = 0; baseCa = 0; baseBlock = 0; itemCapacity = 0; equipped = false; specialItem = false; builtInOrange = false
                }
                else {
                    selectedPreset = preset.id; selectedEnchantments = emptyList(); name = preset.name; description = preset.description
                    level = preset.level.toString(); spaces = preset.spaces.toString(); itemCategory = preset.category
                    price = preset.price.toString(); sourcePage = preset.page; baseCa = preset.ca; baseBlock = preset.blockRd
                    itemCapacity = preset.capacity; equipped = preset.category == "Proteção" || preset.name == "Manoplas"
                    specialItem = preset.special; builtInOrange = preset.category == "Item encantado especial"
                }
            }
            TextInput("Nome", name, onValue = { name = it })
            LongText("Descrição", description, 2) { description = it }
            NumberInput("Nível base (0, 1, 3, 6, 10 ou negativo)", level, { level = it }, -10..10)
            Text("Nível após os encantamentos: ${EquipmentCatalog.levelAfter(level.toIntOrNull() ?: 0, selectedEnchantments)}", style = MaterialTheme.typography.bodySmall)
            TextInput("Espaços (ex.: 0,5)", spaces, onValue = { input ->
                if (input.isEmpty() || input.matches(Regex("\\d{0,3}(?:[.,]\\d{0,2})?"))) spaces = input
            })
            NumberInput("Preço (L$)", price, { price = it }, 0..9999999)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = equipped, onCheckedChange = { equipped = it })
                Text("Equipado / em uso")
            }
            if (sourcePage > 0) Text("Preset do livro · p. $sourcePage", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { showEnchantPicker = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Encantamentos (${selectedEnchantments.size + if (builtInOrange) 1 else 0}/2${if (builtInOrange) " · 1 laranja incluído" else ""})")
            }
            if (selectedEnchantments.isNotEmpty()) Text(selectedItems.joinToString(" · ") { "${it.color}: ${it.name}" }, style = MaterialTheme.typography.bodySmall)
            NumberInput("Bônus direto de PV", pv, { pv = it }, -999..999)
            NumberInput("Bônus direto de PD", pd, { pd = it }, -999..999)
            NumberInput("Bônus direto de Burnout", burnout, { burnout = it }, -99..99)
        }
    }, confirmButton = { TextButton(onClick = {
        if (name.isNotBlank()) {
            val base = level.toIntOrNull() ?: basePreset?.level ?: initial?.baseLevel ?: 0
            val passiveEnchantments = selectedItems.filter { it.color == "Verde" }
            val bonusCa = baseCa + passiveEnchantments.sumOf { it.caBonus }
            val bonusBlock = baseBlock + passiveEnchantments.sumOf { it.blockRdBonus }
            onSave(InventoryEntry(
                name = name.trim(), description = description.trim(), level = EquipmentCatalog.levelAfter(base, selectedEnchantments),
                spaces = spaces.replace(',', '.').toDoubleOrNull() ?: 1.0, pvBonus = pv.toIntOrNull() ?: 0,
                pdBonus = pd.toIntOrNull() ?: 0, burnoutBonus = burnout.toIntOrNull() ?: 0,
                itemCategory = itemCategory, priceLunaris = (price.toIntOrNull() ?: 0) + selectedItems.sumOf { it.price },
                sourcePage = sourcePage, baseLevel = base, equipped = equipped, specialItem = specialItem,
                builtInOrange = builtInOrange, enchantmentIds = selectedEnchantments, caBonus = bonusCa, blockRdBonus = bonusBlock,
                spaceCapacityBonus = itemCapacity
            ))
        }
    }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })

    if (showEnchantPicker) AlertDialog(
        onDismissRequest = { showEnchantPicker = false }, title = { Text("Adicionar encantamento") },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EquipmentCatalog.enchantmentCategories.forEach { color -> FilterChip(selected = enchantColor == color, onClick = { enchantColor = color }, label = { Text(color) }) }
                }
                if (enchantColor == "Vermelho") {
                    Text(EquipmentCatalog.redEnchantmentRule)
                    Text("Artefatos vermelhos disponíveis como itens: ${EquipmentCatalog.items.filter { it.category == "Artefato vermelho" }.joinToString { it.name }}", style = MaterialTheme.typography.bodySmall)
                } else {
                    val totalSlots = selectedEnchantments.size + if (builtInOrange) 1 else 0
                    if (totalSlots >= 2) Text("Este item já tem dois encantamentos, incluindo os que vêm com o item especial.")
                    if (selectedEnchantments.none { EquipmentCatalog.findEnchantment(it)?.color == "Verde" } && enchantColor == "Laranja") Text("Um encantamento laranja exige que exista também um verde (p. 59).")
                    if (builtInOrange && enchantColor == "Laranja") Text("Este item especial já inclui um encantamento laranja.")
                    EquipmentCatalog.enchantments.filter { it.color == enchantColor && (itemCategory == "Personalizado" || enchantmentMatchesItem(it.category, itemCategory, name)) }
                        .forEach { enchantment ->
                            val selected = enchantment.id in selectedEnchantments
                            val canAdd = totalSlots < 2 && (enchantment.color == "Verde" || selectedEnchantments.any { EquipmentCatalog.findEnchantment(it)?.color == "Verde" }) && !(builtInOrange && enchantment.color == "Laranja") && selectedEnchantments.none { EquipmentCatalog.findEnchantment(it)?.color == enchantment.color && enchantment.color != "Verde" }
                            OutlinedButton(onClick = {
                                selectedEnchantments = if (selected) selectedEnchantments - enchantment.id
                                else if (canAdd) selectedEnchantments + enchantment.id
                                else selectedEnchantments
                            }, enabled = selected || canAdd, modifier = Modifier.fillMaxWidth()) {
                                Text("${if (selected) "✓ " else ""}${enchantment.name} · L$ ${enchantment.price} · +${enchantment.levelSteps} nível(is)\n${enchantment.description}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                }
            }
        }, confirmButton = { TextButton(onClick = { showEnchantPicker = false }) { Text("Concluir") } }
    )
}

private fun enchantmentMatchesItem(enchantmentCategory: String, itemCategory: String, itemName: String): Boolean = when (enchantmentCategory) {
    "Arma" -> itemCategory.startsWith("Arma")
    "Arma à distância" -> itemCategory == "Arma impulsora" || itemCategory == "Arma de fogo"
    "Proteção" -> itemCategory == "Proteção"
    "Acessório" -> itemCategory == "Acessório"
    "Instrumento musical" -> itemName.contains("instrumento", true) || itemName.contains("música", true)
    else -> false
}

@Composable
fun AttackDialog(initial: AttackEntry?, onDismiss: () -> Unit, onSave: (AttackEntry) -> Unit) {
    val damageTypes = listOf("Balístico", "Corte", "Eletricidade", "Elemental de Fogo", "Elemental de Água", "Elemental de Relâmpago", "Elemental de Vento", "Elemental de Natureza", "Elemental Puro", "Elemental Corrompido", "Fogo", "Frio", "Impacto", "Perfuração", "Químico")
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var skill by remember { mutableStateOf(initial?.skill ?: "Luta") }
    var damage by remember { mutableStateOf(initial?.damage ?: "1d6") }
    var damageType by remember { mutableStateOf(initial?.damageType ?: "Impacto") }
    var critOn by remember { mutableStateOf((initial?.critOn ?: 20).toString()) }
    var multiplier by remember { mutableStateOf((initial?.critMultiplier ?: 2).toString()) }
    var bonus by remember { mutableStateOf((initial?.bonus ?: 0).toString()) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "Novo ataque" else "Editar ataque") }, text = {
        Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInput("Nome", name, onValue = { name = it })
            DropdownField("Perícia", skill, ALL_SKILLS.map { it.name }) { skill = it }
            TextInput("Dano (ex.: 2d6+3)", damage, onValue = { damage = it })
            DropdownField("Tipo de dano", damageType, damageTypes) { damageType = it }
            NumberInput("Crítico em d20", critOn, { critOn = it }, 2..20)
            NumberInput("Multiplicador", multiplier, { multiplier = it }, 2..10)
            NumberInput("Bônus de ataque", bonus, { bonus = it }, -99..99)
        }
    }, confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onSave(AttackEntry(
        name = name.trim(), skill = skill, damage = damage.trim(), damageType = damageType,
        critOn = critOn.toIntOrNull() ?: 20, critMultiplier = multiplier.toIntOrNull() ?: 2, bonus = bonus.toIntOrNull() ?: 0
    )) }) { Text("Salvar") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } })
}
