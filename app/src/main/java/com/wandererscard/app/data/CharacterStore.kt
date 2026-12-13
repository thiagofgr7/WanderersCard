package com.wandererscard.app.data

import android.content.Context
import com.wandererscard.app.domain.AttackEntry
import com.wandererscard.app.domain.CharacterSheet
import com.wandererscard.app.domain.FeatureEntry
import com.wandererscard.app.domain.InventoryEntry
import com.wandererscard.app.domain.SkillState
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

object CharacterStore {
    private const val FILE_NAME = "characters.json"
    private const val EXPORT_HEADER = "WANDERSCARD-TXT/1\n"

    fun load(context: Context): List<CharacterSheet> = runCatching {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()
        val root = JSONObject(file.readText(Charsets.UTF_8))
        root.optJSONArray("characters").toSheets()
    }.getOrDefault(emptyList())

    fun save(context: Context, sheets: List<CharacterSheet>) {
        val root = JSONObject().put("schema", 1).put("characters", sheets.toJsonArray { toJson() })
        val file = File(context.filesDir, FILE_NAME)
        val temp = File(context.filesDir, "$FILE_NAME.tmp")
        temp.writeText(root.toString(), Charsets.UTF_8)
        if (file.exists() && !file.delete()) error("Não foi possível substituir o arquivo de fichas")
        if (!temp.renameTo(file)) {
            temp.copyTo(file, overwrite = true)
            temp.delete()
        }
    }

    fun exportText(sheet: CharacterSheet): String = EXPORT_HEADER + sheet.toJson().toString(2)

    fun importText(text: String): CharacterSheet {
        val json = text.removePrefix(EXPORT_HEADER).trim()
        require(json.startsWith("{")) { "O arquivo não parece ser uma ficha WanderersCard." }
        return JSONObject(json).toSheet().copy(id = UUID.randomUUID().toString())
    }

    private fun CharacterSheet.toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("photoUri", photoUri); put("element", element)
        put("origin", origin); put("level", level); put("characterClass", characterClass); put("path", path); put("classTrail", classTrail)
        put("attributes", JSONObject(attributes)); put("initialAttributes", JSONObject(initialAttributes))
        put("currentPv", currentPv); put("currentPd", currentPd); put("retainedPd", retainedPd); put("burnout", burnout)
        put("awakened", awakened); put("awakeningPv", awakeningPv); put("awakeningPd", awakeningPd)
        put("awakeningEmotion", awakeningEmotion); put("natureSubdomain", natureSubdomain)
        put("resonantElements", JSONArray(resonantElements)); put("windBonusSkill", windBonusSkill)
        put("currencyLunaris", currencyLunaris)
        put("skills", skills.toJsonArray { JSONObject().put("name", name).put("training", training).put("bonusDice", bonusDice).put("flatBonus", flatBonus) })
        put("powers", powers.toJsonArray { toJson() }); put("elementalAbilities", elementalAbilities.toJsonArray { toJson() })
        put("inventory", inventory.toJsonArray { toJson() }); put("complications", complications.toJsonArray { toJson() })
        put("attacks", attacks.toJsonArray { toJson() })
        put("history", history); put("personality", personality); put("objectives", objectives); put("notes", notes)
    }

    private fun FeatureEntry.toJson() = JSONObject().apply {
        put("name", name); put("description", description); put("element", element); put("source", source)
        put("rulePage", rulePage); put("cd", cd); put("pdCost", pdCost); put("actionCost", actionCost)
        put("pvBonus", pvBonus); put("pdBonus", pdBonus); put("burnoutBonus", burnoutBonus); put("presetId", presetId)
        put("category", category); put("range", range); put("affectedTargets", affectedTargets); put("duration", duration)
        put("resistanceTest", resistanceTest); put("area", area); put("featureLevel", featureLevel)
        put("pvPerLevelBonus", pvPerLevelBonus); put("pdPerLevelBonus", pdPerLevelBonus); put("pdPerOddLevelBonus", pdPerOddLevelBonus); put("caBonus", caBonus)
        put("usesIntForInventory", usesIntForInventory)
        put("attributeModifiers", JSONObject(attributeModifiers)); put("skillDiceModifiers", JSONObject(skillDiceModifiers)); put("skillFlatModifiers", JSONObject(skillFlatModifiers))
    }

    private fun InventoryEntry.toJson() = JSONObject().apply {
        put("name", name); put("description", description); put("level", level); put("spaces", spaces)
        put("pvBonus", pvBonus); put("pdBonus", pdBonus); put("burnoutBonus", burnoutBonus)
        put("itemCategory", itemCategory); put("priceLunaris", priceLunaris); put("sourcePage", sourcePage); put("baseLevel", baseLevel)
        put("equipped", equipped); put("specialItem", specialItem); put("builtInOrange", builtInOrange); put("enchantmentIds", JSONArray(enchantmentIds))
        put("caBonus", caBonus); put("caIncludesDom", caIncludesDom); put("blockRdBonus", blockRdBonus)
        put("spaceCapacityBonus", spaceCapacityBonus); put("pvPerLevelBonus", pvPerLevelBonus)
    }

    private fun AttackEntry.toJson() = JSONObject().apply {
        put("name", name); put("skill", skill); put("damage", damage); put("damageType", damageType)
        put("critOn", critOn); put("critMultiplier", critMultiplier); put("bonus", bonus)
    }

    private fun JSONObject.toSheet() = CharacterSheet(
        id = optString("id", UUID.randomUUID().toString()), name = optString("name"), photoUri = optString("photoUri"),
        element = optString("element", "Fogo"), origin = optString("origin"), level = optInt("level", 1).coerceIn(1, 12),
        characterClass = optString("characterClass", "Aventureiro"), path = optString("path"), classTrail = optString("classTrail"),
        attributes = optJSONObject("attributes").toIntMap(), initialAttributes = optJSONObject("initialAttributes").toIntMap(),
        currentPv = optInt("currentPv"), currentPd = optInt("currentPd"), retainedPd = optInt("retainedPd").coerceAtLeast(0), burnout = optInt("burnout"),
        awakened = optBoolean("awakened"), awakeningPv = optInt("awakeningPv"), awakeningPd = optInt("awakeningPd"),
        awakeningEmotion = optString("awakeningEmotion"), natureSubdomain = optString("natureSubdomain"),
        resonantElements = optJSONArray("resonantElements").toStringList(), windBonusSkill = optString("windBonusSkill"),
        currencyLunaris = optInt("currencyLunaris").coerceAtLeast(0),
        skills = optJSONArray("skills").toSkills(), powers = optJSONArray("powers").toFeatures(),
        elementalAbilities = optJSONArray("elementalAbilities").toFeatures(), inventory = optJSONArray("inventory").toInventory(),
        complications = optJSONArray("complications").toFeatures(), attacks = optJSONArray("attacks").toAttacks(),
        history = optString("history"), personality = optString("personality"), objectives = optString("objectives"), notes = optString("notes")
    )

    private fun JSONObject?.toIntMap(): Map<String, Int> = buildMap {
        this@toIntMap ?: return@buildMap
        val keys = keys()
        while (keys.hasNext()) { val key = keys.next(); put(key, optInt(key)) }
    }

    private fun inferFeatureCategory(source: String, presetId: String): String = when {
        presetId.startsWith("class:") || presetId.startsWith("trail:") || source.startsWith("Classe:") || source.startsWith("Trilha:") -> "Classe"
        presetId.startsWith("path:") || source.startsWith("Caminho elemental") -> "Caminho"
        presetId.startsWith("origin:") || source.startsWith("Origem:") -> "Origem"
        presetId.startsWith("wanderer:") || source.contains("Andarilho", true) -> "Andarilho"
        presetId.startsWith("elemental-power:") || presetId.startsWith("awakening:") || source.startsWith("Poder elemental") || source.startsWith("Despertar elemental") || source.startsWith("Habilidade elemental") -> "Elemental"
        source.contains("Complicação · Deficiências") -> "Deficiências"
        source.contains("Complicação · Condições crônicas") -> "Condições crônicas"
        source.contains("Complicação · Traços de personalidade") -> "Traços de personalidade"
        else -> "Personalizado"
    }

    private fun JSONObject.toFeature() = FeatureEntry(
        name = optString("name"), description = optString("description"), element = optString("element"), source = optString("source"),
        rulePage = optInt("rulePage"), cd = optInt("cd"), pdCost = optInt("pdCost"), actionCost = optInt("actionCost"),
        pvBonus = optInt("pvBonus"), pdBonus = optInt("pdBonus"), burnoutBonus = optInt("burnoutBonus"), presetId = optString("presetId"),
        category = optString("category").ifBlank { inferFeatureCategory(optString("source"), optString("presetId")) },
        range = optString("range"), affectedTargets = optString("affectedTargets"), duration = optString("duration"),
        resistanceTest = optString("resistanceTest"), area = optString("area"), featureLevel = optInt("featureLevel"),
        pvPerLevelBonus = optInt("pvPerLevelBonus"), pdPerLevelBonus = optInt("pdPerLevelBonus"), pdPerOddLevelBonus = optInt("pdPerOddLevelBonus"),
        caBonus = optInt("caBonus"), usesIntForInventory = optBoolean("usesIntForInventory"),
        attributeModifiers = optJSONObject("attributeModifiers").toIntMap(), skillDiceModifiers = optJSONObject("skillDiceModifiers").toIntMap(),
        skillFlatModifiers = optJSONObject("skillFlatModifiers").toIntMap()
    )

    private fun JSONObject.toInventory() = InventoryEntry(
        name = optString("name"), description = optString("description"), level = optInt("level"), spaces = optDouble("spaces", 1.0),
        pvBonus = optInt("pvBonus"), pdBonus = optInt("pdBonus"), burnoutBonus = optInt("burnoutBonus"),
        itemCategory = optString("itemCategory", "Personalizado"), priceLunaris = optInt("priceLunaris"),
        sourcePage = optInt("sourcePage"), baseLevel = optInt("baseLevel", optInt("level")), equipped = optBoolean("equipped"),
        specialItem = optBoolean("specialItem"), builtInOrange = optBoolean("builtInOrange"), enchantmentIds = optJSONArray("enchantmentIds").toStringList(),
        caBonus = optInt("caBonus"), caIncludesDom = optBoolean("caIncludesDom"), blockRdBonus = optInt("blockRdBonus"),
        spaceCapacityBonus = optInt("spaceCapacityBonus"), pvPerLevelBonus = optInt("pvPerLevelBonus")
    )

    private fun JSONObject.toAttack() = AttackEntry(
        name = optString("name"), skill = optString("skill", "Luta"), damage = optString("damage", "1d6"),
        damageType = optString("damageType", "Impacto"), critOn = optInt("critOn", 20), critMultiplier = optInt("critMultiplier", 2), bonus = optInt("bonus")
    )

    private fun JSONArray?.toSheets(): List<CharacterSheet> = mapNotNull { (it as? JSONObject)?.toSheet() }
    private fun JSONArray?.toSkills(): List<SkillState> = mapNotNull {
        (it as? JSONObject)?.let { o -> SkillState(o.optString("name"), o.optInt("training"), o.optInt("bonusDice"), o.optInt("flatBonus")) }
    }
    private fun JSONArray?.toFeatures(): List<FeatureEntry> = mapNotNull { (it as? JSONObject)?.toFeature() }
    private fun JSONArray?.toInventory(): List<InventoryEntry> = mapNotNull { (it as? JSONObject)?.toInventory() }
    private fun JSONArray?.toAttacks(): List<AttackEntry> = mapNotNull { (it as? JSONObject)?.toAttack() }
    private fun JSONArray?.toStringList(): List<String> = mapNotNull { it as? String }

    private inline fun <T> List<T>.toJsonArray(make: T.() -> JSONObject) = JSONArray().apply { forEach { put(it.make()) } }

    private inline fun <T> JSONArray?.mapNotNull(transform: (Any?) -> T?): List<T> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { transform(opt(it)) }
    }
}
