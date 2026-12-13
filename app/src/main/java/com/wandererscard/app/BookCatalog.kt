package com.wandererscard.app

import android.content.Context
import com.wandererscard.app.domain.ALL_SKILLS
import com.wandererscard.app.domain.Attribute
import com.wandererscard.app.domain.Element
import com.wandererscard.app.domain.FeatureEntry
import org.json.JSONArray
import java.util.Locale

data class BookPreset(
    val id: String,
    val name: String,
    val description: String,
    val group: String,
    val page: Int,
    val element: String = "",
    val cd: Int = 0,
    val pdCost: Int = 0,
    val actionCost: Int = 0,
    val target: LibraryTarget,
    val category: String = "Personalizado",
    val range: String = "",
    val affectedTargets: String = "",
    val duration: String = "",
    val resistanceTest: String = "",
    val area: String = "",
    val featureLevel: Int = 0,
    val pvBonus: Int = 0,
    val pdBonus: Int = 0,
    val pvPerLevelBonus: Int = 0,
    val pdPerLevelBonus: Int = 0,
    val pdPerOddLevelBonus: Int = 0,
    val caBonus: Int = 0,
    val usesIntForInventory: Boolean = false,
    val attributeModifiers: Map<String, Int> = emptyMap(),
    val skillDiceModifiers: Map<String, Int> = emptyMap(),
    val skillFlatModifiers: Map<String, Int> = emptyMap()
) {
    fun feature() = FeatureEntry(
        name = name,
        description = description,
        element = element,
        source = group,
        rulePage = page,
        cd = cd,
        pdCost = pdCost,
        actionCost = actionCost,
        presetId = id,
        category = category,
        range = range,
        affectedTargets = affectedTargets,
        duration = duration,
        resistanceTest = resistanceTest,
        area = area,
        featureLevel = featureLevel,
        pvBonus = pvBonus,
        pdBonus = pdBonus,
        pvPerLevelBonus = pvPerLevelBonus,
        pdPerLevelBonus = pdPerLevelBonus,
        pdPerOddLevelBonus = pdPerOddLevelBonus,
        caBonus = caBonus,
        usesIntForInventory = usesIntForInventory,
        attributeModifiers = attributeModifiers,
        skillDiceModifiers = skillDiceModifiers,
        skillFlatModifiers = skillFlatModifiers
    )
}

data class OriginPreset(val name: String, val skills: String, val power: String, val page: Int)
data class ClassTrailPreset(val name: String, val characterClass: String, val stageTwo: String, val stageThree: String, val page: Int)
data class PathPreset(val name: String, val stageOne: String, val page: Int)

object BookCatalog {
    val complicationCategories = listOf("Deficiências", "Condições crônicas", "Traços de personalidade")

    private fun skillPenalty(names: List<String>, dice: Int = -1) = names.associateWith { dice }
    private fun skillsUsing(attribute: Attribute, dice: Int = -1) = ALL_SKILLS.filter { attribute in it.attributes }.associate { it.name to dice }

    val complicationPresets = listOf(
        complication("Deficiente Intelectual", "Deficiências", "O personagem tem um tempo de aprendizado muito maior que a média e dificuldade para compreender coisas complicadas. O personagem perde 1 ponto de Inteligência e sofre -1d4 em perícias baseadas nesse atributo.", 138,
            attributes = mapOf(Attribute.INT.name to -1), skills = skillsUsing(Attribute.INT)),
        complication("Cegueira total", "Deficiências", "O personagem não enxerga. O personagem fica desprevenido e lento, não pode fazer testes de Percepção para observar e sofre -2d4 em testes de ataque à distância. Você pode anular a condição de lento se usar algo ou alguém para te guiar, como um bastão ou um cão guia. Você fica imune à condição Cego.", 138,
            skills = skillPenalty(listOf("Arremesso", "Arquearia", "Balística"), -2)),
        complication("Cegueira parcial", "Deficiências", "O personagem não enxerga muito bem. O personagem fica Desprevenido e sofre -2d4 em testes de Percepção para observar e em testes de ataque à distância.", 138,
            skills = skillPenalty(listOf("Percepção", "Arremesso", "Arquearia", "Balística"), -2)),
        complication("Mobilidade limitada", "Deficiências", "O personagem fica lento, vulnerável e sofre -1d4 em testes de Atletismo, Acrobacia, Pilotagem e Reflexos.", 138,
            skills = skillPenalty(listOf("Atletismo", "Acrobacia", "Pilotagem", "Reflexos"))),
        complication("Paraplégico", "Deficiências", "O personagem perdeu os movimentos das pernas. O personagem fica imóvel e vulnerável. Caso ele tenha algo para auxiliar sua locomoção (como uma muleta ou cadeira de rodas), a condição de imóvel é substituída por lento.", 138),
        complication("Frágil", "Deficiências", "O personagem tem um físico frágil. O personagem perde 1 ponto de Vigor e Força e sofre -1d4 em testes baseados nesses atributos. Além disso, tem -5 PV máximo.", 138,
            pv = -5, attributes = mapOf(Attribute.VIG.name to -1, Attribute.FOR.name to -1),
            skills = skillsUsing(Attribute.VIG) + skillsUsing(Attribute.FOR)),
        complication("Deficiente de energia", "Deficiências", "O personagem tem uma produção de energia elemental reduzida. O personagem perde 1 ponto de Dom e sofre -1d4 em testes baseados nesse atributo.", 138,
            attributes = mapOf(Attribute.DOM.name to -1), skills = skillsUsing(Attribute.DOM)),
        complication("Pulmão ruim", "Deficiências", "O personagem tem um fôlego péssimo. Sempre que faz um teste baseado em Força perde 1d6 PV. Além disso, você não consegue prender a respiração por um número de rodadas igual a seu Vigor (assim, quando precisa prender a respiração, deve fazer testes de Fortitude a partir da primeira rodada) e sempre que faz uma investida, fica fatigado até o fim da cena.", 138),
        complication("Abráquio", "Deficiências", "O personagem não tem um dos braços. O personagem não pode empunhar itens de duas mãos, perde 1 ponto de Destreza e sofre -1d4 em testes de Acrobacia, Arquearia, Montagem e Pilotagem. Se o personagem utilizar uma prótese robótica encantada, tem as condições anuladas, mas perde o poder adicional que recebe por conta do defeito.", 139,
            attributes = mapOf(Attribute.DES.name to -1), skills = skillPenalty(listOf("Acrobacia", "Arquearia", "Montagem", "Pilotagem"))),
        complication("Surdo", "Deficiências", "O personagem fica com a condição Surdo.", 139),
        complication("Enxaqueca crônica", "Condições crônicas", "O personagem sofre de dores de cabeça constantemente. O personagem fica frustrado e desprevenido.", 139),
        complication("Fumante", "Condições crônicas", "O personagem é viciado em tabaco. No início de toda cena, o personagem precisa gastar uma ação para fumar, se não fica enjoado até que fume. Além disso, em cenas de combate, o personagem precisa rolar 1d6 no início de cada rodada; se o resultado for 1, começa a tossir e perde seu turno.", 139),
        complication("Depressivo", "Condições crônicas", "O personagem não tem vontade de fazer coisas. O personagem perde 2 PD por nível e sofre -1d4 em testes de Vontade.", 138,
            pdPerLevel = -2, skills = skillPenalty(listOf("Vontade"))),
        complication("Teimoso", "Traços de personalidade", "O personagem não pode ajudar ou receber ajuda enquanto estiver consciente e sofre -1d4 em perícias sociais.", 138,
            skills = ALL_SKILLS.filter { Attribute.CAR in it.attributes }.associate { it.name to -1 }),
        complication("Nostálgico", "Traços de personalidade", "O personagem se prende a visões idealizadas de um passado que nunca ocorreu e se torna presa fácil para manipulação. O personagem perde 1 ponto de Mente e sofre -1d4 em testes de Intuição e Vontade.", 138,
            attributes = mapOf(Attribute.MEN.name to -1), skills = skillPenalty(listOf("Intuição", "Vontade"))),
        complication("Rabugento", "Traços de personalidade", "O personagem é difícil de aguentar. O personagem perde 1 ponto de Carisma e sofre -1d4 em testes baseados nesse atributo, com exceção de Intimidação.", 138,
            attributes = mapOf(Attribute.CAR.name to -1), skills = ALL_SKILLS.filter { Attribute.CAR in it.attributes && it.name != "Intimidação" }.associate { it.name to -1 })
    )

    private fun complication(
        name: String, category: String, description: String, page: Int, pv: Int = 0, pdPerLevel: Int = 0,
        attributes: Map<String, Int> = emptyMap(), skills: Map<String, Int> = emptyMap()
    ) = BookPreset(
        id = "complication:${name.lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]+"), "-").trim('-')}",
        name = name, description = description, group = "Complicação · $category", page = page,
        target = LibraryTarget.COMPLICATION, category = category, pvBonus = pv, pdPerLevelBonus = pdPerLevel,
        attributeModifiers = attributes, skillDiceModifiers = skills
    )

    val origins = """
        Andarilho|Sobrevivência, Fortitude|Calejado|81
        Acadêmico|Conhecimento, Intuição|Dedução Apurada|81
        Acompanhante|Enganação, Diplomacia|Noite inesquecível|81
        Agente de saúde|Intuição, Medicina|Técnica medicinal|81
        Amigo dos animais|Adestramento, Percepção|Companheiro animal|81
        Amnésico|À escolha do mestre|Distúrbio de Lembranças|82
        Arqueiro|Arremesso, Arquearia|Tiro ao alvo|82
        Artista|Artes, Enganação|Dom Artístico|82
        Artista de Rua|Artes, Furtividade|Passando o chapéu|82
        Artista elemental|Artes, perícia de dom à escolha|Controle artístico|82
        Atleta|Acrobacia, Atletismo|Competitivo|82
        Bombeiro|Atletismo, Fortitude|Controle de crise|83
        Caçador de Espectros|Iniciativa, Investigação|Presa marcada|83
        Caçador de recompensas|Iniciativa, Vontade|Basta pagar|83
        Cientista maluco|Ciências, Tecnologia|Eureka!|83
        Conspiracionista|Investigação, Enganação|Eu avisei|83
        Construtor civil|Montagem, Urbanismo|Planejamento urbano|84
        Cozinheiro|Culinária, Diplomacia|A moda da casa|84
        Criminoso|Crime, Furtividade|Um malandro e um otário|84
        Detetive|Investigação, Percepção|Elementar, meu caro Watson|84
        DJ|Artes, Percepção|Batida perfeita|84
        Engenheiro|Montagem, Tecnologia|Ferramenta favorita|84
        Entregador|Pilotagem, Urbanismo|Chega rapidinho|85
        Ex-Atleta|Atletismo, Reflexos|Ainda tenho|85
        Ex-Membro de Gangue|Intimidação, Luta|Respeito das ruas|85
        Explorador|Fortitude, Sobrevivência|Guia do explorador|85
        Fanático por espectros|Conhecimento, Vontade|Esse dai eu conheço!|85
        Farmacêutico|Ciências, Medicina|Fórmula secreta|85
        Fotógrafo|Percepção, Artes|Olho da câmera|86
        Golpista|Enganação, Intuição|Cara de pau|86
        Herói local|Diplomacia, Iniciativa|Boa reputação|86
        Influenciador|Diplomacia, Enganação|Influência digital|86
        Influente|Diplomacia, Intuição|Conheço alguém|86
        Jornalista|Conhecimento, Diplomacia|Entrevista surpresa|87
        Lutador elementalista|Luta, Revestimento|Técnica explosiva|87
        Lutador tradicional|Luta, Reflexos|Técnica refinada|87
        Magnata|Diplomacia, Intuição|Renda fixa|87
        Mecânico|Montagem, Tecnologia|Gambiarra|87
        Mestre elemental|Duas perícias de dom à escolha|Projeção mestra|87
        Militar|Balística, Tática|Atirador de elite|88
        Motorista|Pilotagem, Reflexos|Com ou sem emoção?|88
        Policial|Percepção, Reflexos|Patrulha|88
        Prodígio|Intuição, Sorte|Genialidade|88
        Proto-Humano|Luta, perícia de dom à escolha|Modificação genética|88
        Químico|Ciências, Intuição|Regra de 3|88
        Repositor de mercado|Fortitude, Vontade|Escala 6x1|89
        Romancista de fandom|Artes, Conhecimento|Fanservice|89
        Segurança Particular|Percepção, Tática|Fique atrás de mim|89
        Sobrevivencialista|Sobrevivência, Montagem|Preparado para tudo|89
        Streamer|Tecnologia, Diplomacia|Ao vivo|89
        Técnico de Laboratório|Ciências, Montagem|Procedimento padrão|89
        Técnico em encantamentos|Encantamento, Tecnologia|Proficiente em encantamentos|90
        T.I|Montagem, Tecnologia|Abrir um chamado|90
        Voluntário|Medicina, Diplomacia|Não abandona ninguém|90
    """.trimIndent().lines().filter(String::isNotBlank).map { row ->
        val fields = row.split('|')
        OriginPreset(fields[0], fields[1], fields[2], fields[3].toInt())
    }

    val paths = listOf(
        PathPreset("Emissor", "Amplo controle", 129),
        PathPreset("Infusor", "Respira e concentra", 130),
        PathPreset("Revestidor", "Corpo aprimorado", 131),
        PathPreset("Encantador", "Abreviação de comandos", 132)
    )

    val classStages = listOf(
        Triple("Vanguarda", "Linha de frente", 123), Triple("Monge", "Ataque pesado", 124),
        Triple("Atirador", "Tiro certeiro", 125), Triple("Médico", "Curandeiro", 126),
        Triple("Estrategista", "Comandar", 127), Triple("Aventureiro", "Hora de aventura", 128)
    )

    val classTrails = listOf(
        ClassTrailPreset("Durão", "Vanguarda", "Indestrutível", "Invencível", 123),
        ClassTrailPreset("Duelista", "Vanguarda", "Revidar", "Finalizar", 123),
        ClassTrailPreset("Pugilista", "Monge", "Punho de ferro", "Golpe devastador", 124),
        ClassTrailPreset("Mestre das armas", "Monge", "Perfeitamente balanceado", "Técnica letal", 124),
        ClassTrailPreset("Caçador", "Atirador", "Disparo furtivo", "Disparo mortal", 125),
        ClassTrailPreset("Franco-Atirador", "Atirador", "Precisão de elite", "Um tiro, uma morte", 125),
        ClassTrailPreset("Apotecário", "Médico", "Farmacologista", "Isso, é veneno", 126),
        ClassTrailPreset("Socorrista", "Médico", "Primeiros socorros", "Até o último homem", 126),
        ClassTrailPreset("Músico Itinerante", "Estrategista", "Som inspirador", "Bardo de guerra", 127),
        ClassTrailPreset("Comandante", "Estrategista", "Redirecionar", "Controle de campo", 127),
        ClassTrailPreset("Especialista", "Aventureiro", "Prático", "Multifuncional", 128),
        ClassTrailPreset("Explorador", "Aventureiro", "Insistente", "Perseverante", 128)
    )

    private data class RulePage(val page: Int, val text: String)
    @Volatile private var cachedPages: List<RulePage>? = null
    @Volatile private var cachedPresets: List<BookPreset>? = null

    fun presets(context: Context): List<BookPreset> {
        cachedPresets?.let { return it }
        return synchronized(this) {
            cachedPresets ?: buildPresets(pages(context)).also { cachedPresets = it }
        }
    }

    fun originPower(context: Context, preset: OriginPreset): FeatureEntry {
        return originPower(pages(context), preset)
    }

    fun pathPower(context: Context, preset: PathPreset): FeatureEntry = stageFeature(
        pages(context), preset.page, preset.stageOne, 1, "Caminho elemental: ${preset.name}", "path:${preset.name.lowercase(Locale.ROOT)}:1"
    )

    fun trailPower(context: Context, preset: ClassTrailPreset): FeatureEntry = stageFeature(
        pages(context), preset.page, preset.stageTwo, 2, "Trilha: ${preset.characterClass} · ${preset.name}",
        "trail:${preset.characterClass.lowercase(Locale.ROOT)}:${preset.name.lowercase(Locale.ROOT)}"
    )

    fun trailFeatures(context: Context, preset: ClassTrailPreset, level: Int): List<FeatureEntry> = buildList {
        add(trailPower(context, preset))
        if (level >= 12) add(stageFeature(
            pages(context), preset.page, preset.stageThree, 3, "Trilha: ${preset.characterClass} · ${preset.name}",
            "trail:${preset.characterClass.lowercase(Locale.ROOT)}:${preset.name.lowercase(Locale.ROOT)}:12"
        ))
    }

    private fun buildPresets(pages: List<RulePage>): List<BookPreset> {
        val output = mutableListOf<BookPreset>()
        origins.forEach { origin ->
            val feature = originPower(pages, origin)
            output += preset(feature, "Origem: ${origin.name}", LibraryTarget.POWER)
        }
        classStages.forEach { (characterClass, title, pageNumber) ->
            val feature = stageFeature(pages, pageNumber, title, 1, "Classe: $characterClass", "class:${characterClass.lowercase(Locale.ROOT)}")
            output += preset(feature, "Classe: $characterClass", LibraryTarget.POWER)
        }
        classTrails.forEach { trail ->
            val stageTwo = stageFeature(pages, trail.page, trail.stageTwo, 2, "Trilha: ${trail.characterClass} · ${trail.name}", "trail:${trail.characterClass.lowercase(Locale.ROOT)}:${trail.name.lowercase(Locale.ROOT)}")
            val stageThree = stageFeature(pages, trail.page, trail.stageThree, 3, "Trilha: ${trail.characterClass} · ${trail.name}", "trail:${trail.characterClass.lowercase(Locale.ROOT)}:${trail.name.lowercase(Locale.ROOT)}:12")
            output += preset(stageTwo, "Trilha: ${trail.characterClass} · ${trail.name}", LibraryTarget.POWER)
            output += preset(stageThree, "Trilha: ${trail.characterClass} · ${trail.name} · Nível 12", LibraryTarget.POWER)
        }
        paths.forEach { path ->
            val pathText = page(pages, path.page)
            val marker = pathText.indexOf("CAMINHO DO ${path.name.uppercase(Locale.ROOT)}")
            val segment = if (marker >= 0) pathText.substring(marker) else pathText
            val stageNames = when (path.name) {
                "Emissor" -> listOf("Amplo controle", "Amplo alcance", "Ampla maestria")
                "Infusor" -> listOf("Respira e concentra", "Concentração total", "Foco perfeito")
                "Revestidor" -> listOf("Corpo aprimorado", "Corpo otimizado", "Corpo elemental")
                else -> listOf("Abreviação de comandos", "Abreviação de glifos", "Nova linguagem")
            }
            stageNames.forEachIndexed { index, name ->
                val feature = stageFeatureFromText(segment, path.page, name, index + 1, "Caminho elemental: ${path.name}", "path:${path.name.lowercase(Locale.ROOT)}:${index + 1}")
                output += preset(feature, "Caminho elemental: ${path.name} · Estágio ${index + 1}", LibraryTarget.POWER)
            }
        }

        output += elementalPowers(pages)
        output += wandererPowers(pages)
        output += classStagesAndTrails(pages)
        output += elementalAbilities(pages)
        output += complicationPresets
        return output.distinctBy { it.id }
    }

    private fun elementalPowers(pages: List<RulePage>): List<BookPreset> {
        val groups = listOf(
            Triple("Fogo", "PODERES ELEMENTAIS DO DOM DO FOGO", 94) to listOf("Despertar das chamas", "Ressonância elemental", "Aprender Habilidade Elemental", "Visão de calor", "Sangue fervente", "Resistência Infernal", "Compreensão ardente", "Vontade do fogo", "Punhos de fogo", "Interação elétrica", "Liberar faíscas"),
            Triple("Água", "PODERES ELEMENTAIS DO DOM DA ÁGUA", 96) to listOf("Despertar da fluidez", "Ressonância elemental", "Aprender Habilidade Elemental", "Fluidez corporal", "Maré persistente", "Sonar", "Sangue frio", "Isolamento térmico", "Retenção líquida", "Maré crescente", "Fonte termal"),
            Triple("Eletricidade", "PODERES ELEMENTAIS DO DOM DA ELETRICIDADE", 98) to listOf("Despertar elétrico", "Ressonância elemental", "Aprender Habilidade Elemental", "Forma de energia", "Carga estática", "Reflexos acelerados", "Recarregar", "Interação calorosa", "Soco trovão", "Sinapse acelerada", "Imã"),
            Triple("Vento", "PODERES ELEMENTAIS DO DOM DO VENTO", 100) to listOf("Ressonância elemental", "Aprender Habilidade Elemental", "Corrente Delta", "Peso pena", "Vácuo aéreo", "Fluxo de oxigênio", "Passos leves", "Olhos da tempestade", "Energia leve", "Fluxo confuso", "Liberdade Aérea"),
            Triple("Natureza", "PODERES ELEMENTAIS DO DOM DA NATUREZA", 102) to listOf("Despertar da criação", "Ressonância elemental", "Aprender Habilidade Elemental", "Segunda especialização", "Bioeletricidade", "Cristais condutores", "Esporos ácidos", "Corpo hidromineral", "Feromônios naturais", "Sentido sísmico", "Núcleo magmático")
        )
        return groups.flatMap { (groupInfo, names) ->
            val (element, marker, startPage) = groupInfo
            val endPage = if (element == "Fogo" || element == "Água" || element == "Eletricidade" || element == "Vento" || element == "Natureza") startPage + 1 else startPage
            val text = (startPage..endPage).joinToString("\n") { page(pages, it) }
            val markerIndex = text.indexOf(marker).let { if (it < 0) 0 else it + marker.length }
            val starts = names.mapNotNull { name -> text.indexOf(name, markerIndex).takeIf { it >= 0 }?.let { it to name } }.sortedBy { it.first }
            starts.mapIndexed { index, (position, name) ->
                val end = starts.getOrNull(index + 1)?.first ?: text.length
                val body = text.substring((position + name.length).coerceAtMost(end), end).trim().trimStart(':', '.', ' ')
                val pageNumber = pageAtCombinedPosition(pages, startPage, endPage, position, "\n")
                val id = "elemental-power:${element.lowercase(Locale.ROOT)}:${name.lowercase(Locale.ROOT)}"
                BookPreset(id, name, body, "Poder elemental · $element", pageNumber, element, target = LibraryTarget.POWER, category = "Elemental")
            }
        }
    }

    private fun wandererPowers(pages: List<RulePage>): List<BookPreset> {
        val namesByPage = listOf(
            133 to listOf("Mãos pesadas", "Artista Marcial", "Treinamento Militar", "Empunhadura dupla", "Saque rápido", "Utensílio favorito", "Projeção favorita", "Pescador nato", "Parceiro animal", "Coletor", "Vitalidade reforçada", "Mente blindada", "Energia otimizada"),
            134 to listOf("Diletante", "Eclético", "Atraente", "Duro de matar", "Inventário Otimizado", "Treinamento em perícias", "Ninja viajante", "Armadurado", "Tropa de choque", "Armamento pesado", "Reflexos de Combate", "Espírito Incansável", "Instinto de Sobrevivência", "Veterano de Guerra", "Precisão Mortal"),
            135 to listOf("Aproveitar Abertura", "Fôlego Extra", "Adaptável", "Um passo à frente", "Golpe Calculado", "Viajante Experiente", "Espírito Competitivo", "Determinação Absoluta", "Leitura de Combate", "Especialista", "Segundo Fôlego", "Mestre das Adversidades", "Agressividade", "Duelista", "Caçador", "Golpe Demolidor"),
            136 to listOf("Perseguidor", "Inabalável", "Ritmo de Combate", "Última Investida", "Passo Fantasma", "Escalador Nato", "Queda Controlada", "Corrida Contínua", "Giro Defensivo", "Corpo Resistente", "Recuperação Impressionante", "Pele Endurecida", "Incentivador", "Proteção Instintiva", "Sincronia", "Presença Marcante", "Língua de Ouro", "Leitor de Pessoas"),
            137 to listOf("Fama", "Olhos de Águia", "Cartógrafo", "Mãos Rápidas", "Calculista", "Contra-Ataque Aprimorado", "Especialista em Brechas", "Adaptação", "Fluxo de Combate", "Combo estelar", "Macabro")
        )
        val entries = namesByPage.flatMap { (pageNumber, names) ->
            val text = page(pages, pageNumber)
            val marker = if (pageNumber == 133) text.indexOf("PODERES DE ANDARILHO").coerceAtLeast(0) else 0
            val starts = names.mapNotNull { name -> text.indexOf(name, marker).takeIf { it >= 0 }?.let { it to name } }.sortedBy { it.first }
            starts.mapIndexed { index, (position, name) ->
                val end = starts.getOrNull(index + 1)?.first ?: text.length
                val extracted = text.substring((position + name.length).coerceAtMost(end), end).trim().trimStart(':', '.', ' ')
                val body = if (name == "Golpe Demolidor") extracted.removeSuffix(" Um").trimEnd() else extracted
                val automaticEffects = when (name) {
                    "Vitalidade reforçada" -> mapOf("pvPerLevelBonus" to 1)
                    "Mente blindada" -> mapOf("pdPerOddLevelBonus" to 1)
                    else -> emptyMap()
                }
                val skillBonuses = when (name) {
                    "Vitalidade reforçada" -> mapOf("Fortitude" to 2)
                    "Mente blindada" -> mapOf("Vontade" to 2)
                    "Energia otimizada" -> mapOf("Emissão" to 2, "Infusão" to 2, "Revestimento" to 2, "Encantamento" to 2)
                    else -> emptyMap()
                }
                BookPreset(
                    "wanderer:${name.lowercase(Locale.ROOT)}", name, body, "Poder de Andarilho", pageNumber,
                    target = LibraryTarget.POWER, category = "Andarilho",
                    pvPerLevelBonus = automaticEffects["pvPerLevelBonus"] ?: 0,
                    pdPerOddLevelBonus = automaticEffects["pdPerOddLevelBonus"] ?: 0,
                    usesIntForInventory = name == "Inventário Otimizado",
                    skillFlatModifiers = skillBonuses
                )
            }
        }
        val optimizedEnergyContinuation = page(pages, 134).substringBefore("Diletante").trim()
        val demolidorContinuation = page(pages, 136).substringBefore("Perseguidor").trim()
        return entries.map { entry ->
            when (entry.name) {
                "Energia otimizada" -> entry.copy(description = "${entry.description} $optimizedEnergyContinuation".trim())
                "Golpe Demolidor" -> entry.copy(description = "${entry.description} Um $demolidorContinuation".trim())
                else -> entry
            }
        }
    }

    private fun classStagesAndTrails(pages: List<RulePage>): List<BookPreset> = buildList {
        classStages.forEach { (characterClass, title, pageNumber) ->
            val feature = stageFeature(pages, pageNumber, title, 1, "Classe: $characterClass", "class:${characterClass.lowercase(Locale.ROOT)}")
            add(preset(feature, "Classe: $characterClass", LibraryTarget.POWER))
        }
        classTrails.forEach { trail ->
            val second = stageFeature(pages, trail.page, trail.stageTwo, 2, "Trilha: ${trail.characterClass} · ${trail.name}", "trail:${trail.characterClass.lowercase(Locale.ROOT)}:${trail.name.lowercase(Locale.ROOT)}")
            val third = stageFeature(pages, trail.page, trail.stageThree, 3, "Trilha: ${trail.characterClass} · ${trail.name}", "trail:${trail.characterClass.lowercase(Locale.ROOT)}:${trail.name.lowercase(Locale.ROOT)}:12")
            add(preset(second, "Trilha: ${trail.characterClass} · ${trail.name} · Estágio 2", LibraryTarget.POWER))
            add(preset(third, "Trilha: ${trail.characterClass} · ${trail.name} · Estágio 3", LibraryTarget.POWER))
        }
    }

    private fun elementalAbilities(pages: List<RulePage>): List<BookPreset> {
        val selected = (106..117).map { pageNumber ->
            RulePage(pageNumber, page(pages, pageNumber).replace(Regex("\\s+"), " ").trim())
        }
        val combined = selected.joinToString("\n") { it.text }
        val offsets = selected.mapIndexed { index, p -> p.page to selected.take(index).sumOf { it.text.length + 1 } }.toMap()
        val header = Regex("(?<mode>(?:EMISSÃO|INFUSÃO|REVESTIMENTO)(?:\\s*/\\s*(?:EMISSÃO|INFUSÃO|REVESTIMENTO))?)\\s+⬥\\s+(?<element>[^⬥]+?)\\s+⬥\\s+CD\\s+(?<cd>\\d+)\\s+⬥\\s+(?<pd>\\d+)\\s+PD\\s+⬥\\s+NÍVEL\\s+(?<level>\\d+)")
        val starts = header.findAll(combined).mapNotNull { match ->
            val priorText = combined.substring(0, match.range.first)
            val candidateStart = priorText.lastIndexOf('.') + 1
            val rawName = combined.substring(candidateStart, match.range.first).trim()
            val clean = rawName
                .replace(Regex("^(?:(?:FOGO|ÁGUA|ELETRICIDADE|VENTO|NATUREZA|MÚLTIPLOS|GERAIS)\\s+)+"), "")
                .replace(Regex("^(?:Requer\\s+Nível\\s+\\d+\\s+)+"), "")
                .trim()
            if (clean.isBlank() || clean.length > 80) return@mapNotNull null
            val start = combined.lastIndexOf(clean, match.range.first).takeIf { it >= candidateStart } ?: return@mapNotNull null
            val pageNumber = offsets.entries.lastOrNull { it.value <= start }?.key ?: 106
            val elementText = match.groups["element"]?.value.orEmpty().replace(Regex("\\s+"), " ").trim()
            ParsedAbilityHeader(start, clean, match, pageNumber, elementText)
        }.distinctBy { it.start }.sortedBy { it.start }.toList()
        return starts.mapIndexed { index, headerInfo ->
            val match = headerInfo.match
            val bodyStart = match.range.last + 1
            val end = starts.getOrNull(index + 1)?.start ?: combined.length
            val parsed = parseAbilityMetadata(combined.substring(bodyStart, end).trim())
            val mode = match.groups["mode"]?.value.orEmpty().replace(Regex("\\s+"), " ").trim()
            val idPart = headerInfo.name.lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]+"), "-").trim('-')
            val elementId = headerInfo.element.substringBefore(" (").lowercase(Locale.ROOT).replace(" ", "-")
            BookPreset(
                id = "elemental-ability:$idPart:$elementId", name = headerInfo.name, description = parsed.description,
                group = "Habilidade elemental · $mode", page = headerInfo.page,
                element = headerInfo.element, cd = match.groups["cd"]?.value?.toIntOrNull() ?: 0,
                pdCost = match.groups["pd"]?.value?.toIntOrNull() ?: 0, actionCost = parsed.actionCost,
                target = LibraryTarget.ABILITY, category = "Elemental", range = parsed.range,
                affectedTargets = parsed.targets, duration = parsed.duration, resistanceTest = parsed.resistance,
                area = parsed.area, featureLevel = match.groups["level"]?.value?.toIntOrNull() ?: 0
            )
        }.filter { it.name.isNotBlank() }
    }

    private data class ParsedAbilityHeader(
        val start: Int, val name: String, val match: MatchResult, val page: Int, val element: String
    )

    private data class ParsedAbilityMetadata(
        val description: String, val actionCost: Int, val range: String, val targets: String,
        val duration: String, val resistance: String, val area: String
    )

    private fun parseAbilityMetadata(source: String): ParsedAbilityMetadata {
        val segment = source.replace(Regex("\\s+"), " ").trim()
        val action = Regex("Ação:\\s*(\\d+)\\s*PA").find(segment)
        val range = Regex("Alcance:\\s*(.*?)(?=\\s+(?:Alvo|Área|Duração|TR):|$)").find(segment)
        val targets = Regex("Alvo:\\s*(.*?)(?=\\s+(?:Área|Duração|TR):|$)").find(segment)
        val area = Regex("Área:\\s*(.*?)(?=\\s+(?:Duração|TR):|$)").find(segment)
        val duration = Regex("Duração:\\s*(Instantânea|Cena|Sustentada|Permanente|Retida|\\d+\\s+(?:rodadas?|turnos?|minutos?|horas?|dias?)(?:\\s+por\\s+\\w+)?)").find(segment)
        val resistance = Regex("TR:\\s*(?:Fortitude|Reflexos|Vontade|Atletismo|Vigor|Dom)(?:\\s+(?:anula|parcial|reduz\\s+à\\s+metade|reduz\\s+pela\\s+metade|evita|sofre\\s+metade))?").find(segment)
        val metadataEnd = listOfNotNull(action?.range?.last, range?.range?.last, targets?.range?.last, area?.range?.last, duration?.range?.last, resistance?.range?.last).maxOrNull() ?: -1
        val description = segment.substring((metadataEnd + 1).coerceAtMost(segment.length)).trim().trimStart(':', '.', ' ')
        fun MatchResult?.valueOrBlank() = this?.groupValues?.getOrNull(1)?.trim().orEmpty()
        return ParsedAbilityMetadata(
            description = description,
            actionCost = action?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0,
            range = range.valueOrBlank(), targets = targets.valueOrBlank(), duration = duration.valueOrBlank(),
            resistance = resistance?.value?.substringAfter("TR:")?.trim().orEmpty(), area = area.valueOrBlank()
        )
    }

    private fun stageFeature(pages: List<RulePage>, pageNumber: Int, title: String, stage: Int, group: String, id: String): FeatureEntry =
        stageFeatureFromText(page(pages, pageNumber), pageNumber, title, stage, group, id)

    private fun stageFeatureFromText(text: String, pageNumber: Int, title: String, stage: Int, group: String, id: String): FeatureEntry {
        val marker = "Estágio $stage - $title"
        val markerStart = text.indexOf(marker)
        val start = if (markerStart >= 0) markerStart + marker.length else text.indexOf(title).takeIf { it >= 0 } ?: 0
        val nextStage = text.indexOf("Estágio ", start).takeIf { it >= 0 } ?: text.length
        val description = text.substring(start.coerceAtMost(nextStage), nextStage).trim().trimStart(':', '.', ' ')
        val category = when {
            group.startsWith("Classe:") || group.startsWith("Trilha:") -> "Classe"
            group.startsWith("Caminho elemental:") -> "Caminho"
            group.startsWith("Poder elemental") -> "Elemental"
            group.contains("Andarilho", true) -> "Andarilho"
            group.startsWith("Origem:") -> "Origem"
            else -> "Personalizado"
        }
        return FeatureEntry(name = title, description = description, source = group, rulePage = pageNumber, presetId = id, category = category)
    }

    private fun originPower(pages: List<RulePage>, preset: OriginPreset): FeatureEntry {
        val text = page(pages, preset.page)
        val powerStart = text.indexOf(preset.power)
        val start = (powerStart + preset.power.length).coerceIn(0, text.length)
        val end = text.indexOf("L$ Inicial:", start)
        val description = if (powerStart >= 0 && end > start) text.substring(start, end).trim().trimStart(':', '.', ' ')
            else "O texto completo não está disponível no índice offline. Consulte o livro de regras na página ${preset.page}."
        return FeatureEntry(
            name = preset.power, description = description,
            source = "Origem: ${preset.name}", rulePage = preset.page,
            presetId = "origin:${preset.name.lowercase(Locale.ROOT)}", category = "Origem",
            pvPerLevelBonus = if (preset.power == "Calejado") 1 else 0
        )
    }

    private fun preset(feature: FeatureEntry, group: String, target: LibraryTarget) = BookPreset(
        feature.presetId, feature.name, feature.description, group, feature.rulePage, feature.element,
        feature.cd, feature.pdCost, feature.actionCost, target,
        category = feature.category, range = feature.range, affectedTargets = feature.affectedTargets,
        duration = feature.duration, resistanceTest = feature.resistanceTest, area = feature.area,
        featureLevel = feature.featureLevel, pvBonus = feature.pvBonus, pdBonus = feature.pdBonus,
        pvPerLevelBonus = feature.pvPerLevelBonus, pdPerLevelBonus = feature.pdPerLevelBonus, caBonus = feature.caBonus,
        pdPerOddLevelBonus = feature.pdPerOddLevelBonus, usesIntForInventory = feature.usesIntForInventory,
        attributeModifiers = feature.attributeModifiers, skillDiceModifiers = feature.skillDiceModifiers, skillFlatModifiers = feature.skillFlatModifiers
    )

    private fun pages(context: Context): List<RulePage> {
        cachedPages?.let { return it }
        return synchronized(this) {
            cachedPages ?: runCatching {
                val array = JSONArray(context.applicationContext.assets.open("rules_index.json").bufferedReader(Charsets.UTF_8).use { it.readText() })
                (0 until array.length()).map { index -> array.getJSONObject(index).let { RulePage(it.getInt("page"), it.getString("text")) } }
            }.getOrDefault(emptyList()).also { cachedPages = it }
        }
    }

    private fun page(pages: List<RulePage>, pageNumber: Int): String = pages.firstOrNull { it.page == pageNumber }?.text.orEmpty()

    private fun pageAtCombinedPosition(pages: List<RulePage>, first: Int, last: Int, position: Int, separator: String): Int {
        var cursor = 0
        for (number in first..last) {
            val size = page(pages, number).length
            if (position < cursor + size) return number
            cursor += size + separator.length
        }
        return last
    }
}
