package com.wandererscard.app

import com.wandererscard.app.domain.InventoryEntry
import java.util.Locale

data class ItemPreset(
    val id: String, val name: String, val category: String, val level: Int, val spaces: Double,
    val page: Int, val description: String = "", val price: Int = 0, val ca: Int = 0,
    val blockRd: Int = 0, val capacity: Int = 0, val special: Boolean = false
) {
    fun inventory(): InventoryEntry = InventoryEntry(
        name = name, description = description, level = level, spaces = spaces,
        itemCategory = category, priceLunaris = price, sourcePage = page, baseLevel = level,
        equipped = category == "Proteção" || name == "Manoplas", specialItem = special,
        builtInOrange = category == "Item encantado especial",
        caBonus = ca, blockRdBonus = blockRd, spaceCapacityBonus = capacity
    )
}

data class EnchantmentPreset(
    val id: String, val name: String, val color: String, val category: String,
    val page: Int, val price: Int, val description: String, val levelSteps: Int = 1,
    val caBonus: Int = 0, val blockRdBonus: Int = 0
)

object EquipmentCatalog {
    private val itemRows = """
        Arma ágil|Soqueira|0|1|41|Arma corpo a corpo|0
        Arma ágil|Faca|0|1|41|Dano 1d4; crítico 19/x3|0
        Arma ágil|Ninjato|0|1|41|Dano 1d6; crítico 19|0
        Arma ágil|Punhal|0|1|41|Dano 1d4; crítico x3|0
        Arma ágil|Florete|1|1|41|Dano 1d6; crítico 18|0
        Arma ágil|Nunchaku|0|1|41|Dano 1d8; crítico x2|0
        Arma ágil|Sanjiegun|1|2|41|Dano 1d10; crítico 19|0
        Arma ágil|Shuriken|1|0.5|41|Dano 1d4; crítico x2|0
        Arma ágil|Porrete|0|1|41|Dano 1d6; crítico x2|0
        Arma ágil|Bastão bo|0|2|41|Dano 1d6; crítico x2|0
        Arma ágil|Katana|1|1|41|Dano 1d10; crítico 19|0
        Arma ágil|Lança|0|1|41|Dano 1d6; crítico x2; alcance curto|0
        Arma ágil|Espada|1|1|41|Dano 1d10; crítico 19|0
        Arma ágil|Foice de guerra|0|1|41|Dano 2d4; crítico 19|0
        Arma ágil|Foice comum|0|2|41|Dano 1d4; crítico x4|0
        Arma ágil|Alabarda|1|2|41|Dano 1d12; crítico x3|0
        Arma ágil|Ganchos gêmeos|0|2|41|Dano 1d4; crítico x4|0
        Arma ágil|Correntes leves|0|1|41|Dano 1d8; crítico x2|0
        Arma ágil|Machado|1|1|41|Dano 1d8; crítico x3|0
        Arma ágil|Martelo|0|1|41|Dano 1d6; crítico x2|0
        Arma pesada|Manoplas|1|2|42|Dano 1d8; bloqueio concede +2 RD|0|0|2
        Arma pesada|Marreta|1|1|42|Dano 3d4; crítico x2|0
        Arma pesada|Machado de guerra|1|2|42|Dano 1d12; crítico x3|0
        Arma pesada|Martelo de guerra|3|2|42|Dano 2d10; crítico 19|0
        Arma pesada|Clava|1|1|42|Dano 3d6; crítico x2|0
        Arma pesada|Montante|1|2|42|Dano 2d6; crítico 19|0
        Arma pesada|Correntes pesadas|1|2|42|Dano 1d12; crítico 19|0
        Arma pesada|Motosserra|3|2|42|Dano 3d6; crítico 19/x3|0
        Arma pesada|Nodachi|1|2|42|Dano 1d12; crítico 18|0
        Arma impulsora|Arco|0|1|43|Dano 1d6; crítico x3|0
        Munição|Flechas|0|1|43|Munição para arco|50
        Arma impulsora|Arco composto|1|1|43|Dano 1d10; crítico x3|0
        Arma impulsora|Yumi|1|1|43|Dano 1d10; crítico 18|0
        Arma impulsora|Besta|1|2|43|Dano 1d12; crítico 19|0
        Arma impulsora|Estilingue|0|1|43|Dano 1d6; crítico x2|0
        Munição|Bolas de aço|0|0.5|43|Munição para estilingue|30
        Arma de fogo|Pistola|1|1|44|Dano 1d12; crítico 18|0
        Arma de fogo|Revólver|1|1|44|Dano 2d6; crítico 19/x3|0
        Arma de fogo|Fuzil de caça|1|2|44|Dano 2d8; crítico 19/x3|0
        Arma de fogo|Submetralhadora|1|2|44|Dano 2d6; crítico 19/x3|0
        Arma de fogo|Escopeta|1|2|44|Dano 4d6; crítico x3|0
        Arma de fogo|Escopeta cano duplo|3|2|44|Dano 6d6; crítico x3|0
        Arma de fogo|Fuzil de assalto|3|2|44|Dano 2d10; crítico 19/x3|0
        Arma de fogo|Sniper|6|2|44|Dano 2d10; crítico 19/x3|0
        Arma de fogo|Minigun|6|3|44|Dano 3d12; crítico 19/x3|0
        Arma de fogo|Revólver elemental|3|1|44|Dano 2d8 elemental; crítico 19/x3|0
        Munição|Balas curtas|0|1|45|Munição de arma curta|100
        Munição|Balas longas|0|1|45|Munição de arma longa|200
        Munição|Balas elementais|1|1|45|Munição elemental|500
        Arma de fogo|Fuzil elemental|6|2|45|Dano 2d12 elemental; crítico 19/x3|0
        Munição|Munição jurada|10|1|45|Munição especial|0
        Proteção|Proteção leve|1|2|48|Bônus de +5 CA|100|5
        Proteção|Proteção pesada|3|5|48|Bônus de +10 CA; RD 2 contra balístico, corte, impacto e perfuração; -5 em perícias afetadas pela carga|300|10
        Proteção|Escudo|1|2|48|Bônus de +2 CA; acumula com proteção|75|2
        Acessório|Brinco de andarilho|0|0.5|48|Acessório|20
        Acessório|Sapatos de corrida|1|1|48|Acessório|50
        Acessório|Luva de arco|1|1|48|Acessório|50
        Acessório|Chapéu de palha|0|1|48|Acessório|30
        Acessório|Sketchbook|0|1|48|Acessório|30
        Acessório|Óculos de precisão|1|1|48|Acessório|75
        Acessório|Enciclopédia|0|1|48|Acessório|45
        Acessório|Gazuas|1|1|48|Acessório|30
        Acessório|Livro de receitas|1|1|48|Acessório|50
        Acessório|Máscara|1|1|48|Acessório|50
        Acessório|Caderno de anotações|1|1|48|Acessório|50
        Acessório|Faixa de foco|1|1|48|Acessório|50
        Acessório|Kit Médico|1|1|48|Acessório|75
        Acessório|Kit de ferramentas|1|1|48|Acessório|75
        Acessório|Óculos de drible|1|1|48|Acessório|75
        Acessório|Amuleto sagrado|0|0.5|48|Acessório|20
        Acessório|Instrumento de trilha|1|1|48|Acessório|45
        Acessório|Manual de eletrônica|0|1|48|Acessório|50
        Acessório|Atlas|1|1|48|Acessório|75
        Explosivo|Granada de atordoamento|0|1|49|Explosivo|75
        Explosivo|Granada de fragmentação|1|1|49|Explosivo|120
        Explosivo|Granada de fumaça|0|1|49|Explosivo|75
        Explosivo|Bomba elemental|3|1|49|Explosivo elemental|175
        Medicamento|Cicatrizante|1|1|50|Medicamento|50
        Medicamento|Cigarros|0|0.5|50|Consumo|10
        Medicamento|Antibiótico|1|0.5|50|Medicamento|35
        Medicamento|Antídoto|1|0.5|50|Medicamento|35
        Medicamento|Antiemético|1|0.5|50|Medicamento|35
        Medicamento|Antihistamínico|1|0.5|50|Medicamento|35
        Medicamento|Anti-inflamatório|1|0.5|50|Medicamento|35
        Medicamento|Antitérmico|1|0.5|50|Medicamento|35
        Medicamento|Broncodilatador|1|0.5|50|Medicamento|35
        Medicamento|Coagulante|1|0.5|50|Medicamento|35
        Medicamento|Arsênico|3|0.5|50|Substância tóxica|75
        Medicamento|Beladona|3|0.5|50|Substância tóxica|75
        Medicamento|Clorofórmio|6|1|50|Substância tóxica|120
        Medicamento|Curare|3|0.5|50|Substância tóxica|75
        Medicamento|Estricnina|6|0.5|50|Substância tóxica|150
        Medicamento|Inseticida|3|1|50|Substância tóxica|75
        Medicamento|Sonífero|3|0.5|50|Substância tóxica|75
        Medicamento|Ricina|6|0.5|50|Substância tóxica|200
        Medicamento|Cianeto de potássio|10|1|50|Substância tóxica|500
        Utilitário|Arpéu|0|1|51|Utilitário|30
        Utilitário|Binóculos|0|1|51|Utilitário|50
        Utilitário|Cinto tático|1|1|51|Utilitário|50
        Utilitário|Kit de sobrevivência|0|2|51|Utilitário|75
        Utilitário|Kit de ferramentas de culinária|0|2|51|Utilitário|75
        Utilitário|Corda|0|1|51|Utilitário|25
        Utilitário|Celular de jornada|0|1|51|Utilitário|100
        Utilitário|Celular|0|1|51|Utilitário|400
        Utilitário|Lanterna|0|1|51|Utilitário|50
        Utilitário|Mochila de trilha|1|0|51|Aumenta a capacidade em 3 espaços|85|0|0|3
        Utilitário|Purificador de água|0|1|51|Utilitário|50
        Utilitário|Caneta permanente|0|0.5|51|Utilitário|10
        Utilitário|Saco de dormir|0|1|51|Utilitário|35
        Utilitário|Roupas de frio|0|1|51|Utilitário|50
        Utilitário|Cantil|0|1|51|Utilitário|20
        Utilitário|Isqueiro|0|0.5|51|Utilitário|20
        Utilitário|Paraquedas|1|2|51|Utilitário|60
        Utilitário|Bateria solar|0|1|51|Utilitário|50
        Utilitário|Bússola|0|0.5|51|Utilitário|15
        Utilitário|Relógio|1|0.5|51|Utilitário|100
        Utilitário|Instrumento musical|0|1|51|Utilitário|100
        Utilitário|Máscara de gás|0|1|51|Utilitário|85
        Utilitário|Vara de pesca|0|1|51|Utilitário|50
        Suprimento|Madeira|0|1|54|Material|30
        Suprimento|Erva medicinal|0|0.5|54|Material|40
        Suprimento|Maçã|0|0.5|54|Alimento|10
        Suprimento|Laranja|0|0.5|54|Alimento|12
        Suprimento|Arroz|0|1|54|Alimento|20
        Suprimento|Feijão|0|1|54|Alimento|22
        Suprimento|Cenoura|0|0.5|54|Alimento|12
        Suprimento|Repolho|0|1|54|Alimento|12
        Suprimento|Cebola|0|0.5|54|Alimento|12
        Suprimento|Bife|0|1|54|Alimento|30
        Suprimento|Carne de ave|0|1|54|Alimento|25
        Suprimento|Peixe|0|1|54|Alimento|20
        Suprimento|Presunto|0|1|54|Alimento|35
        Suprimento|Flor doce|0|0.5|54|Alimento|10
        Suprimento|Pimenta|0|0.5|54|Alimento|15
        Suprimento|Menta|0|0.5|54|Alimento|10
        Suprimento|Açúcar|0|1|54|Alimento|15
        Suprimento|Farinha|0|1|54|Alimento|15
        Suprimento|Leite|0|1|54|Alimento|20
        Suprimento|Manteiga|0|1|54|Alimento|20
        Suprimento|Tofu|0|1|54|Alimento|25
        Item encantado especial|Projetor de barreira|3|1|63|Item encantado especial; consulte o livro para os efeitos|1500
        Item encantado especial|Adaga de argola|3|1|63|Arma especial; 2d4 corte|1200
        Item encantado especial|Desfibrilador automático|3|1|64|Item encantado especial; consulte o livro para os efeitos|1200
        Item encantado especial|Prótese robótica encantada|3|1|64|Item encantado especial; consulte o livro para os efeitos|1500
        Item encantado especial|Suplemento elemental|3|0.5|64|Recupera 3d10+4 PD; requer ativação|200
        Item encantado especial|Catalisador de emissão|3|1|64|Aumenta CD de emissões em +5; consumo único|200
        Item encantado especial|Potencializador de emissão|3|1|64|Aumenta dano de emissões em +2 dados; uso único|200
        Artefato vermelho|Lâmina dos sete ventos forjadores|10|1|65|3d10 corte; duas mãos; restrita a usuário de Vento com sangue Kagura|0
        Artefato vermelho|Cubo de dispersão|10|1|66|Utilitário; restrito a usuário de Fogo ou Relâmpago com sangue Ember|0
        Artefato vermelho|Bastão do Andarilho de Olhos Cor-de-rosa|10|2|67|5d6 impacto; crítico x3/19; duas mãos|0
    """.trimIndent().lines().mapNotNull { line ->
        val f = line.split('|')
        if (f.size < 7) null else ItemPreset(
            id = "item:" + f[1].lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]+"), "-").trim('-'),
            category = f[0], name = f[1], level = f[2].toInt(), spaces = f[3].toDouble(), page = f[4].toInt(),
            description = "${f[5]} (p. ${f[4]})", price = f[6].toInt(), ca = f.getOrNull(7)?.toIntOrNull() ?: 0,
            blockRd = f.getOrNull(8)?.toIntOrNull() ?: 0, capacity = f.getOrNull(9)?.toIntOrNull() ?: 0,
            special = f[0] == "Item encantado especial" || f[0] == "Artefato vermelho"
        )
    }

    val items: List<ItemPreset> = itemRows.map { it.copy(
        ca = when (it.name) { "Proteção leve" -> 5; "Proteção pesada" -> 10; "Escudo" -> 2; else -> it.ca },
        blockRd = if (it.name == "Manoplas") 2 else it.blockRd
    ) }

    val enchantments = listOf(
        EnchantmentPreset("g-dano", "Aumentar dano", "Verde", "Arma", 60, 500, "+2 nas rolagens de dano da arma"),
        EnchantmentPreset("g-direcionar", "Direcionar dano", "Verde", "Arma", 60, 500, "+1d4 nos testes de ataque da arma"),
        EnchantmentPreset("g-fraqueza", "Revelar fraqueza", "Verde", "Arma", 60, 500, "Aumenta a margem de crítico em +2"),
        EnchantmentPreset("g-expandir-emissao", "Expandir emissão", "Verde", "Arma", 60, 600, "Aumenta o alcance de emissões em um passo"),
        EnchantmentPreset("g-acelerar-emissao", "Acelerar emissão", "Verde", "Arma", 60, 700, "Reduz em 1 PA o custo de ação de uma emissão"),
        EnchantmentPreset("g-repelir-alvo", "Repelir alvo", "Verde", "Arma", 60, 600, "Lança o alvo quatro quadrados para longe"),
        EnchantmentPreset("g-converter-dano", "Converter dano", "Verde", "Arma", 60, 500, "Converte o dano da arma para outro tipo"),
        EnchantmentPreset("g-apressar-saque", "Apressar saque", "Verde", "Arma", 60, 400, "Permite sacar a arma como ação livre"),
        EnchantmentPreset("g-infundir", "Infundir", "Verde", "Arma", 60, 700, "Permite Infusão básica sem treino; com treino, reduz seu custo de ação em 1 PA"),
        EnchantmentPreset("g-manipular-arma", "Manipular arma", "Verde", "Arma", 60, 700, "Aumenta alcance de Manipulação de objetos e remove custo de PV"),
        EnchantmentPreset("g-revelar-presa", "Revelar presa", "Verde", "Arma à distância", 60, 500, "A arma ignora camuflagem"),
        EnchantmentPreset("g-inverter-repulsao", "Inverter repulsão", "Verde", "Arma à distância", 60, 600, "Projéteis podem atingir até três alvos em linha reta"),
        EnchantmentPreset("g-revestir", "Revestir", "Verde", "Proteção", 60, 700, "Permite Revestimento básico sem treino; com treino, reduz custo de ação em 1 PA"),
        EnchantmentPreset("g-limitar-dano", "Limitar dano", "Verde", "Proteção", 60, 400, "+1 CA da proteção", caBonus = 1),
        EnchantmentPreset("g-impedir-dano", "Impedir dano", "Verde", "Proteção", 60, 500, "+2 RD da proteção"),
        EnchantmentPreset("g-repelir-efeito", "Repelir efeito", "Verde", "Proteção", 60, 600, "+6 RD da proteção contra um tipo de dano"),
        EnchantmentPreset("g-aumentar-efeito", "Aumentar efeito", "Verde", "Acessório", 60, 300, "Dobra bônus de perícia fornecido pelo acessório"),
        EnchantmentPreset("g-vincular-efeito", "Vincular efeito", "Verde", "Acessório", 60, 300, "+1 em uma perícia adicional"),
        EnchantmentPreset("g-reduzir-tamanho", "Reduzir tamanho", "Verde", "Acessório", 60, 300, "Reduz em 1 o espaço ocupado"),
        EnchantmentPreset("g-aumentar-volume", "Aumentar volume", "Verde", "Instrumento musical", 60, 500, "Deixa surdos os seres em alcance curto"),
        EnchantmentPreset("g-expulsar-inimigos", "Expulsar inimigos", "Verde", "Instrumento musical", 60, 700, "TR de Vontade para inimigos se aproximarem até alcance curto"),
        EnchantmentPreset("g-inspirar-alma", "Inspirar alma", "Verde", "Instrumento musical", 60, 700, "+1 PA para seres em alcance curto enquanto toca"),
        EnchantmentPreset("o-destruir-alma", "Destruir alma internamente", "Laranja", "Arma", 61, 1200, "Ignora RD; dano só pode ser curado com descanso", 2),
        EnchantmentPreset("o-roubar-energia", "Roubar energia elemental, direcionar a si", "Laranja", "Arma", 61, 1200, "Ao acertar, gaste 2 PD para curar 2d10 PV", 2),
        EnchantmentPreset("o-repelir-atrair", "Repelir-Expandir, Atrair-Direcionar", "Laranja", "Arma", 61, 1000, "Arma corpo a corpo arremessável, alcance curto, +1 dado ao arremessar e retorna", 2),
        EnchantmentPreset("o-manipular-elemento", "Manipular elemento ambiente", "Laranja", "Arma", 61, 1000, "Escolha um dom; reduz em 3 PD o custo de habilidades do mesmo dom", 2),
        EnchantmentPreset("o-direcionamento", "Gerar direcionamento forçado", "Laranja", "Arma", 61, 1500, "+1 multiplicador crítico; gaste 3 PD para +3 margem de crítico", 2),
        EnchantmentPreset("o-cortar-alvo", "Cortar alvo, expandir ferida", "Laranja", "Arma", 61, 1500, "+1d8 corte; gaste 2 PD ao acertar para sangramento cumulativo", 2),
        EnchantmentPreset("o-transformar-corpo", "Transformar corpo em elemento", "Laranja", "Arma", 61, 1200, "Escolha dom; gaste 2 PD para +5 no ataque e converter dano em elemental", 2),
        EnchantmentPreset("o-repetir-momento", "Repetir momento passado-instantâneo", "Laranja", "Arma", 61, 1500, "Uma vez por turno, gaste 2 PD ao acertar para ataque extra", 2),
        EnchantmentPreset("o-armazenar-projecao", "Armazenar projeção de energia elemental", "Laranja", "Arma", 61, 1200, "Armazena uma habilidade elemental para descarregar ao acertar", 2),
        EnchantmentPreset("o-inverter-impacto", "Inverter direcionamento de impacto", "Laranja", "Proteção", 62, 1000, "Um terço do dano recebido também atinge o atacante", 2),
        EnchantmentPreset("o-acelerar-coracao", "Acelerar taxa cardíaca, expandir vasos", "Laranja", "Proteção", 62, 1500, "+3 quadrados de deslocamento e +2d4 em testes baseados em Vigor", 2),
        EnchantmentPreset("o-sentir-perigo", "Sentir perigo, acelerar reação", "Laranja", "Proteção", 62, 1200, "Não pode ser pego desprevenido; soma Dom à CA", 2),
        EnchantmentPreset("o-retardar-impacto", "Retardar velocidade de impacto", "Laranja", "Proteção", 62, 1500, "Reduz dados de dano recebidos em um passo", 2),
        EnchantmentPreset("o-alma-sangue", "Converter alma em sangue", "Laranja", "Acessório", 62, 1500, "+15 PV temporários e +1 Vigor; não altera PV máximo", 2),
        EnchantmentPreset("o-sinapse", "Acelerar sinapse, expandir foco", "Laranja", "Acessório", 62, 1000, "+1 Inteligência; não altera perícias aprendidas", 2),
        EnchantmentPreset("o-fibras", "Concentrar fibras musculares", "Laranja", "Acessório", 62, 1000, "+1 Força", 2),
        EnchantmentPreset("o-impressao", "Gerar impressão positiva", "Laranja", "Acessório", 62, 1000, "+1 Carisma", 2),
        EnchantmentPreset("o-foco-motor", "Aumentar foco motor", "Laranja", "Acessório", 62, 1000, "+1 Destreza", 2),
        EnchantmentPreset("o-impulsos", "Inverter impulsos primais", "Laranja", "Acessório", 62, 1500, "+5 PD temporários e +1 Mente; não altera PD máximo", 2),
        EnchantmentPreset("o-vincular-corpo-alma", "Vincular corpo e alma", "Laranja", "Acessório", 62, 1500, "+1 Dom", 2),
        EnchantmentPreset("o-concentracao", "Concentração expandida e acelerada", "Laranja", "Acessório", 62, 1500, "+5 CA", 2, caBonus = 5),
        EnchantmentPreset("o-esconder-tecnica", "Esconder técnica, inverter resistência", "Laranja", "Acessório", 62, 1500, "+2 nas CDs de resistência", 2),
        EnchantmentPreset("o-brutalizar", "Brutalizar forma ao máximo", "Laranja", "Instrumento musical", 63, 1500, "Consulte p. 63 do livro", 2),
        EnchantmentPreset("o-acalentar", "Acalentar almas aliadas", "Laranja", "Instrumento musical", 63, 1500, "Consulte p. 63 do livro", 2),
        EnchantmentPreset("o-automatizar", "Automatizar repetição de movimentos", "Laranja", "Instrumento musical", 63, 1500, "Consulte p. 63 do livro", 2)
    )

    val enchantmentCategories = listOf("Verde", "Laranja", "Vermelho")
    val redEnchantmentRule = "Encantamentos vermelhos não podem ser aplicados a itens pela ficha. As armas e artefatos vermelhos do livro são itens especiais e ficam no catálogo de itens (p. 65–67)."

    fun findItem(id: String): ItemPreset? = items.firstOrNull { it.id == id }
    fun findEnchantment(id: String): EnchantmentPreset? = enchantments.firstOrNull { it.id == id }

    fun levelAfter(baseLevel: Int, ids: List<String>): Int {
        val tiers = listOf(0, 1, 3, 6, 10)
        var index = tiers.indexOf(baseLevel).takeIf { it >= 0 } ?: 0
        repeat(ids.sumOf { findEnchantment(it)?.levelSteps ?: 0 }) { index = (index + 1).coerceAtMost(tiers.lastIndex) }
        return tiers[index]
    }
}
