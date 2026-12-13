package com.wandererscard.app.domain

import kotlin.math.max

enum class Element(val label: String, val color: Long) {
    FIRE("Fogo", 0xFFE8782E),
    WIND("Vento", 0xFF26A69A),
    WATER("Água", 0xFF3288D4),
    ELECTRICITY("Eletricidade", 0xFFE5B800),
    NATURE("Natureza", 0xFF388E3C);

    companion object {
        fun fromLabel(value: String): Element = entries.firstOrNull { it.label.equals(value, true) } ?: FIRE
    }
}

enum class Attribute(val label: String, val short: String) {
    FOR("Força", "FOR"), DES("Destreza", "DES"), VIG("Vigor", "VIG"),
    CAR("Carisma", "CAR"), MEN("Mente", "MEN"), INT("Inteligência", "INT"), DOM("Dom", "DOM")
}

data class SkillSpec(val name: String, val attributes: List<Attribute>, val trainedOnly: Boolean = false, val burdenSensitive: Boolean = false)
data class SkillState(val name: String, val training: Int = 0, val bonusDice: Int = 0, val flatBonus: Int = 0)

data class FeatureEntry(
    val name: String = "",
    val description: String = "",
    val element: String = "",
    val source: String = "",
    val rulePage: Int = 0,
    val cd: Int = 0,
    val pdCost: Int = 0,
    val actionCost: Int = 0,
    val pvBonus: Int = 0,
    val pdBonus: Int = 0,
    val burnoutBonus: Int = 0,
    val presetId: String = "",
    val category: String = "Personalizado",
    val range: String = "",
    val affectedTargets: String = "",
    val duration: String = "",
    val resistanceTest: String = "",
    val area: String = "",
    val featureLevel: Int = 0,
    val pvPerLevelBonus: Int = 0,
    val pdPerLevelBonus: Int = 0,
    val pdPerOddLevelBonus: Int = 0,
    val caBonus: Int = 0,
    val usesIntForInventory: Boolean = false,
    val attributeModifiers: Map<String, Int> = emptyMap(),
    val skillDiceModifiers: Map<String, Int> = emptyMap(),
    val skillFlatModifiers: Map<String, Int> = emptyMap()
)

data class InventoryEntry(
    val name: String = "",
    val description: String = "",
    val level: Int = 0,
    val spaces: Double = 1.0,
    val pvBonus: Int = 0,
    val pdBonus: Int = 0,
    val burnoutBonus: Int = 0,
    val itemCategory: String = "Personalizado",
    val priceLunaris: Int = 0,
    val sourcePage: Int = 0,
    val baseLevel: Int = level,
    val equipped: Boolean = false,
    val specialItem: Boolean = false,
    val builtInOrange: Boolean = false,
    val enchantmentIds: List<String> = emptyList(),
    val caBonus: Int = 0,
    val caIncludesDom: Boolean = false,
    val blockRdBonus: Int = 0,
    val spaceCapacityBonus: Int = 0,
    val pvPerLevelBonus: Int = 0
)

data class AttackEntry(
    val name: String = "",
    val skill: String = "Luta",
    val damage: String = "1d6",
    val damageType: String = "Impacto",
    val critOn: Int = 20,
    val critMultiplier: Int = 2,
    val bonus: Int = 0
)

data class CharacterSheet(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String = "",
    val photoUri: String = "",
    val element: String = Element.FIRE.label,
    val origin: String = "",
    val level: Int = 1,
    val characterClass: String = "Aventureiro",
    val path: String = "",
    val classTrail: String = "",
    val attributes: Map<String, Int> = defaultAttributes(),
    val initialAttributes: Map<String, Int> = defaultAttributes(),
    val currentPv: Int = 0,
    val currentPd: Int = 0,
    val retainedPd: Int = 0,
    val burnout: Int = 0,
    val awakened: Boolean = false,
    val awakeningPv: Int = 0,
    val awakeningPd: Int = 0,
    val awakeningEmotion: String = "",
    val natureSubdomain: String = "",
    val resonantElements: List<String> = emptyList(),
    val windBonusSkill: String = "",
    val currencyLunaris: Int = 0,
    val skills: List<SkillState> = ALL_SKILLS.map { SkillState(it.name) },
    val powers: List<FeatureEntry> = emptyList(),
    val elementalAbilities: List<FeatureEntry> = emptyList(),
    val inventory: List<InventoryEntry> = emptyList(),
    val complications: List<FeatureEntry> = emptyList(),
    val attacks: List<AttackEntry> = emptyList(),
    val history: String = "",
    val personality: String = "",
    val objectives: String = "",
    val notes: String = ""
) {
    private fun allFeatures(): List<FeatureEntry> = powers + elementalAbilities + complications

    fun stat(attribute: Attribute): Int = (attributes[attribute.name] ?: 0) + allFeatures().sumOf { it.attributeModifiers[attribute.name] ?: 0 }
    fun skillDiceModifier(skillName: String): Int = allFeatures().sumOf { it.skillDiceModifiers[skillName] ?: 0 }
    fun skillFlatModifier(skillName: String): Int = allFeatures().sumOf { it.skillFlatModifiers[skillName] ?: 0 }
    // Kept for importing older sheets; PV/PD use the current retroactive attribute value.
    fun initialStat(attribute: Attribute): Int = stat(attribute)
    fun isFire(): Boolean = Element.fromLabel(element) == Element.FIRE
    fun isOverloaded(): Boolean = inventory.sumOf { it.spaces } > maxSpaces()

    fun maxSpaces(): Int {
        val strength = stat(Attribute.FOR)
        val base = if (strength == -1) 3 else max(0, strength * 5 + 5)
        val intelligenceBonus = if (allFeatures().any { it.usesIntForInventory }) stat(Attribute.INT) * 5 else 0
        return max(0, base + intelligenceBonus + inventory.sumOf { it.spaceCapacityBonus })
    }

    fun armorClass(): Int {
        val featureBonus = allFeatures().sumOf { it.caBonus }
        val itemBonus = inventory.filter { it.equipped }.sumOf { it.caBonus + if (it.caIncludesDom) stat(Attribute.DOM) else 0 }
        return max(0, 10 + stat(Attribute.DES) + featureBonus + itemBonus - if (isOverloaded()) 5 else 0)
    }

    fun blockRdBonus(): Int = inventory.filter { it.equipped }.sumOf { it.blockRdBonus }

    fun itemLimit(level: Int): Int {
        if (level <= 0) return Int.MAX_VALUE
        val row = ITEM_LEVEL_LIMITS[(this.level.coerceIn(1, 12) - 1)]
        val column = when (level) { 1 -> 1; 3 -> 2; 6 -> 3; 10 -> 4; else -> return 0 }
        return row[column]
    }

    fun maxPv(): Int {
        val formula = CLASS_FORMULAS[characterClass] ?: CLASS_FORMULAS.getValue("Aventureiro")
        val growth = (level - 1) * (formula.pvPerLevel + stat(Attribute.VIG))
        val sources = allFeatures().sumOf { it.pvBonus + it.pvPerLevelBonus * level } +
            inventory.sumOf { it.pvBonus + it.pvPerLevelBonus * level }
        return max(1, formula.pvBase + stat(Attribute.VIG) + growth + sources + if (awakened) awakeningPv else 0)
    }

    fun maxPd(): Int {
        val formula = CLASS_FORMULAS[characterClass] ?: CLASS_FORMULAS.getValue("Aventureiro")
        val growth = (level - 1) * (formula.pdPerLevel + stat(Attribute.MEN))
        val sources = allFeatures().sumOf { it.pdBonus + it.pdPerLevelBonus * level + it.pdPerOddLevelBonus * ((level + 1) / 2) } +
            inventory.sumOf { it.pdBonus }
        val maximumBeforeRetention = max(1, formula.pdBase + stat(Attribute.MEN) + growth + sources + if (awakened) awakeningPd else 0)
        return (maximumBeforeRetention - retainedPd).coerceAtLeast(0)
    }

    fun burnoutTarget(): Int = if (isFire()) 5 else 0
    fun totalBurnoutBonus(): Int = powers.sumOf { it.burnoutBonus } + elementalAbilities.sumOf { it.burnoutBonus } +
        inventory.sumOf { it.burnoutBonus } + complications.sumOf { it.burnoutBonus }
    fun currentBurnout(): Int = (burnout + totalBurnoutBonus()).coerceIn(0, burnoutTarget())
}

data class ClassFormula(val pvBase: Int, val pvPerLevel: Int, val pdBase: Int, val pdPerLevel: Int)

val CLASS_NAMES = listOf("Vanguarda", "Monge", "Atirador", "Médico", "Estrategista", "Aventureiro")
val CLASS_FORMULAS = mapOf(
    "Vanguarda" to ClassFormula(20, 6, 3, 3),
    "Monge" to ClassFormula(18, 3, 6, 3),
    "Atirador" to ClassFormula(15, 2, 8, 3),
    "Médico" to ClassFormula(12, 2, 10, 4),
    "Estrategista" to ClassFormula(10, 3, 6, 4),
    "Aventureiro" to ClassFormula(16, 2, 8, 2)
)

val ITEM_LEVEL_LIMITS = listOf(
    listOf(Int.MAX_VALUE, 1, 0, 0, 0), listOf(Int.MAX_VALUE, 2, 0, 0, 0),
    listOf(Int.MAX_VALUE, 3, 1, 0, 0), listOf(Int.MAX_VALUE, 3, 2, 0, 0),
    listOf(Int.MAX_VALUE, 3, 3, 0, 0), listOf(Int.MAX_VALUE, 3, 3, 1, 0),
    listOf(Int.MAX_VALUE, 3, 3, 2, 0), listOf(Int.MAX_VALUE, 3, 3, 3, 0),
    listOf(Int.MAX_VALUE, 3, 3, 3, 0), listOf(Int.MAX_VALUE, 3, 3, 3, 1),
    listOf(Int.MAX_VALUE, 3, 3, 3, 2), listOf(Int.MAX_VALUE, 3, 3, 3, 3)
)

val ALL_SKILLS = listOf(
    SkillSpec("Acrobacia", listOf(Attribute.DES), burdenSensitive = true),
    SkillSpec("Adestramento", listOf(Attribute.CAR), trainedOnly = true),
    SkillSpec("Arremesso", listOf(Attribute.DES, Attribute.FOR)),
    SkillSpec("Arquearia", listOf(Attribute.FOR), trainedOnly = true),
    SkillSpec("Artes", listOf(Attribute.CAR), trainedOnly = true),
    SkillSpec("Atletismo", listOf(Attribute.FOR, Attribute.VIG), burdenSensitive = true),
    SkillSpec("Balística", listOf(Attribute.DES), trainedOnly = true),
    SkillSpec("Ciências", listOf(Attribute.INT)),
    SkillSpec("Conhecimento", listOf(Attribute.INT), trainedOnly = true),
    SkillSpec("Crime", listOf(Attribute.DES), trainedOnly = true, burdenSensitive = true),
    SkillSpec("Culinária", listOf(Attribute.INT, Attribute.DES), trainedOnly = true),
    SkillSpec("Diplomacia", listOf(Attribute.CAR)),
    SkillSpec("Emissão", listOf(Attribute.DOM), trainedOnly = true),
    SkillSpec("Encantamento", listOf(Attribute.INT, Attribute.DOM), trainedOnly = true),
    SkillSpec("Enganação", listOf(Attribute.CAR)),
    SkillSpec("Fortitude", listOf(Attribute.VIG)),
    SkillSpec("Furtividade", listOf(Attribute.DES), burdenSensitive = true),
    SkillSpec("Infusão", listOf(Attribute.DOM), trainedOnly = true),
    SkillSpec("Iniciativa", listOf(Attribute.DES)),
    SkillSpec("Intimidação", listOf(Attribute.CAR)),
    SkillSpec("Intuição", listOf(Attribute.MEN)),
    SkillSpec("Investigação", listOf(Attribute.INT)),
    SkillSpec("Luta", listOf(Attribute.FOR, Attribute.DES)),
    SkillSpec("Medicina", listOf(Attribute.INT)),
    SkillSpec("Montagem", listOf(Attribute.DES)),
    SkillSpec("Percepção", listOf(Attribute.MEN)),
    SkillSpec("Pilotagem", listOf(Attribute.DES), trainedOnly = true),
    SkillSpec("Reflexos", listOf(Attribute.DES)),
    SkillSpec("Religião", listOf(Attribute.INT)),
    SkillSpec("Revestimento", listOf(Attribute.DOM), trainedOnly = true),
    SkillSpec("Sobrevivência", listOf(Attribute.INT)),
    SkillSpec("Sorte", listOf(Attribute.MEN)),
    SkillSpec("Tática", listOf(Attribute.INT), trainedOnly = true),
    SkillSpec("Tecnologia", listOf(Attribute.INT), trainedOnly = true),
    SkillSpec("Urbanismo", listOf(Attribute.INT)),
    SkillSpec("Vontade", listOf(Attribute.MEN))
)

fun defaultAttributes(): Map<String, Int> = Attribute.entries.associate { it.name to 0 }
