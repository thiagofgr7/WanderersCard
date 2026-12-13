package com.wandererscard.app

import com.wandererscard.app.domain.CharacterSheet
import com.wandererscard.app.domain.DiceEngine
import com.wandererscard.app.domain.Element
import com.wandererscard.app.domain.FeatureEntry

val FIRE_AWAKENING_EMOTIONS = listOf("Medo", "Tristeza", "Ódio", "Nojo", "Desesperança", "Sensação de vazio")
val DOMAIN_SKILLS = listOf("Emissão", "Infusão", "Revestimento", "Encantamento")

fun CharacterSheet.registerAwakening(emotion: String = awakeningEmotion): CharacterSheet {
    val (pvDice, pvSides, pdDice, pdSides) = when (Element.fromLabel(element)) {
        Element.FIRE, Element.ELECTRICITY, Element.NATURE -> listOf(1, 12, 2, 8)
        Element.WATER -> listOf(1, 6, 2, 6)
        Element.WIND -> listOf(2, 8, 4, 8)
    }
    val next = copy(
        awakened = true,
        awakeningEmotion = if (Element.fromLabel(element) == Element.FIRE) emotion else "",
        awakeningPv = awakeningPv.takeIf { it > 0 } ?: DiceEngine.roll(pvDice, pvSides).total,
        awakeningPd = awakeningPd.takeIf { it > 0 } ?: DiceEngine.roll(pdDice, pdSides).total
    )
    val feature = awakeningFeature(next)
    return next.copy(powers = next.powers.filterNot { it.presetId.startsWith("awakening:") } + listOfNotNull(feature))
}

fun CharacterSheet.removeAwakening(): CharacterSheet = copy(
    awakened = false,
    powers = powers.filterNot { it.presetId.startsWith("awakening:") }
)

fun awakeningFeature(sheet: CharacterSheet): FeatureEntry? {
    val element = Element.fromLabel(sheet.element)
    val (powerName, powerDescription, rulePage) = when (element) {
        Element.FIRE -> {
            if (sheet.awakeningEmotion !in FIRE_AWAKENING_EMOTIONS) return null
            val condition = when (sheet.awakeningEmotion) {
                "Medo" -> "Abalados"
                "Tristeza" -> "Frustrados"
                "Ódio" -> "Confusos"
                "Nojo" -> "Enjoados"
                "Desesperança" -> "Desprevenidos"
                else -> "Alquebrados"
            }
            Triple("Despertar das chamas · ${sheet.awakeningEmotion}",
                "Você pode gastar uma ação e 1 PD para cada rodada que mantiver o despertar ativo, fazendo com que todos que olharem para você fiquem $condition (TR Vontade, CD Dom evita a condição).", 95)
        }
        Element.WATER -> Triple("Despertar da fluidez",
            "Você passa a poder manifestar gelo e vapor com a habilidade básica e usar habilidades elementais de gelo e vapor.", 96)
        Element.ELECTRICITY -> Triple("Despertar elétrico",
            "Seu deslocamento aumenta em 3 quadrados, sua CA aumenta em +2 e você pode esquivar sem gastar Pontos de Ação.", 98)
        Element.WIND -> return null
        Element.NATURE -> Triple("Despertar da criação",
            "Você pode aprender habilidades elementais de outros dons; danos, bônus e outros benefícios recebidos são reduzidos pela metade.", 102)
    }
    return FeatureEntry(
        name = powerName,
        description = powerDescription,
        element = element.label,
        source = "Despertar elemental",
        rulePage = rulePage,
        category = "Elemental",
        caBonus = if (element == Element.ELECTRICITY) 2 else 0,
        presetId = "awakening:${element.name.lowercase()}"
    )
}
