package com.wandererscard.app.domain

import kotlin.random.Random

 data class DiceResult(val rolls: List<Int>, val modifier: Int, val total: Int, val kept: List<Int> = rolls)

object DiceEngine {
    fun roll(count: Int, sides: Int, modifier: Int = 0, keep: Int = count, highest: Boolean = true, random: Random = Random.Default): DiceResult {
        require(count in 1..100 && sides in setOf(4, 6, 8, 10, 12, 20))
        val rolls = List(count) { random.nextInt(1, sides + 1) }
        val kept = if (keep >= count) rolls else (if (highest) rolls.sortedDescending() else rolls.sorted()).take(keep.coerceAtLeast(1))
        return DiceResult(rolls, modifier, kept.sum() + modifier, kept)
    }

    fun rollDamage(expression: String, criticalMultiplier: Int = 1, random: Random = Random.Default): DiceResult? {
        val match = Regex("^\\s*(\\d+)d(4|6|8|10|12|20)\\s*([+-]\\s*\\d+)?\\s*$", RegexOption.IGNORE_CASE).matchEntire(expression) ?: return null
        val count = match.groupValues[1].toIntOrNull()?.coerceIn(1, 100) ?: return null
        val sides = match.groupValues[2].toIntOrNull() ?: return null
        val modifierText = match.groupValues[3].replace(" ", "")
        val modifier = modifierText.toIntOrNull() ?: 0
        return roll(count * criticalMultiplier.coerceIn(1, 10), sides, modifier, random = random)
    }
}

