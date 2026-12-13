# Regras já mapeadas para o app

As páginas abaixo referem-se à numeração impressa no PDF `docs/references/Wanderers RPG.pdf`.

- **Atributos:** Força (FOR), Destreza (DES), Vigor (VIG), Carisma (CAR), Mente (MEN), Inteligência (INT) e Dom (DOM); planilha `ficha lillian.xlsx`, aba Ficha, linhas 3–9.
- **Faixa de atributos no app:** 0–6, conforme orientação do usuário e a criação de personagem da página 77. A página 7 também descreve o valor -1 para casos especiais; o editor atual não permite esse valor.
- **Testes:** página 1: d20 + um d4 por grau de perícia + atributo. O treinamento vai de 0 a 4 (página 10). O d20 natural 20 é sucesso crítico e natural 1 é falha crítica (página 2). Perícias marcadas `*` sem treino sofrem -5; perícias `#` sofrem -2 quando sobrecarregado (página 10).
- **Perícias:** 36 nomes e atributos base transcritos da ficha (páginas 10–12 e aba Ficha da planilha em branco).
- **Inventário:** máximo de espaços = 5 × Força + 5, exceto Força -1 dá 3 espaços (fórmula na planilha da ficha, aba Ficha, E43). Limites de itens por nível estão na página 38 (níveis de item 0, 1, 3, 6 e 10).
- **Dinheiro:** o saldo em Lunaris (L$) é editável na aba Itens. A origem define o dinheiro inicial (páginas 77 e 81–90) e cada nível concede L$1.000 (página 79); o app ainda não rola nem aplica esses valores automaticamente.
- **Classe de Armadura:** 10 + Destreza + bônus, página 14.
- **PV/PD:** bases e crescimento por classe, páginas 123–128; atributo retroativo, página 77. O atributo atual de Vigor/Mente vale desde o nível 1: `PV = PVbase + VIGatual + (N−1)×(PV/nível + VIGatual) + bônus`; `PD = PDbase + MENatual + (N−1)×(PD/nível + MENatual) + bônus`. `initialAttributes` é mantido apenas para ler fichas antigas e não entra mais na fórmula.
- **Despertares elementais:**
  - Fogo, página 94: 5 de Burnout; o contador aumenta ao subir de nível ou viver emoção negativa intensa. Escolhe uma das seis emoções da página 95. Recebe +1d12 PV e +2d8 PD permanentes, reduz o custo das habilidades em 1 PD (mínimo 1) e ganha “Despertar das chamas”.
  - Água, página 96: pode começar desperto, salvo escolha do jogador. Recebe +1d6 PV e +2d6 PD, a mesma redução mínima de custo e “Despertar da fluidez”.
  - Eletricidade, página 98: DOM 5 e treinamento expert (grau 4) em uma perícia de dom. Recebe +1d12 PV, +2d8 PD, redução de custo e “Despertar elétrico”.
  - Vento, página 100: ressonância com Água. Recebe +2d8 PV, +4d8 PD e redução de custo. Não há poder fixo do despertar; recebe +1d4 em Emissão. A perícia de dom adicional fica registrada sem alterar o grau de treino porque o livro não especifica o grau.
  - Natureza, página 102: requer ressonância com os outros quatro dons e escolha de Geólogo ou Botânico. Recebe +1d12 PV, +2d8 PD, redução de custo e “Despertar da criação”.
- **Presets do livro:** origens, páginas 81–90; habilidades elementais, páginas 106–117; classes e trilhas, páginas 123–128; caminhos elementais, páginas 129–132; poderes de Andarilho, páginas 133–137; poderes elementais passivos, páginas 94–103. Cada preset tem nome, página e entrada própria. O índice offline conserva o texto completo extraído por página; quando a extração não identifica um trecho ou metadado com segurança, a ficha mantém a referência à página em vez de completar a regra por inferência.
- **Ataques:** página 14 e ficha preenchida, aba Habilidades. 20 natural dá crítico; em crítico multiplica dados de dano por 2, mas bônus numéricos nem dados extras de habilidades (página 40).
- **Separação de poderes e complicações:** poderes são classificados como Classe, Caminho, Origem, Andarilho, Elemental ou Personalizado; complicações ficam em Deficiências, Condições crônicas e Traços de personalidade. O livro descreve os três grupos gerais na p. 138 e lista complicações nas pp. 138–139. O app limita a duas complicações, como o limite de poderes adicionais dessas escolhas.
- **Filtro elemental:** poderes elementais e habilidades mostram o dom do personagem. Habilidades com mais de um dom podem ser vistas quando o dom atual aparece entre os elementos. Natureza desperta vê os demais dons, em conformidade com o requisito de ressonância e despertar da p. 102. Uma habilidade personalizada sem elemento continua visível.
- **Efeitos automáticos de poderes:** o cartão marca modificadores aplicados automaticamente. Foram estruturados os efeitos diretos conhecidos: Calejado, +1 PV por nível (origem, p. 81); Vitalidade reforçada, +1 PV por nível e +2 Fortitude (p. 133); Mente blindada, +1 PD nos níveis ímpares e +2 Vontade (p. 133); Energia otimizada, +2 nas perícias de dom (p. 133); Inventário Otimizado, soma 5 × INT ao limite de espaços além da capacidade por Força (p. 134). Complicações com alterações explícitas de atributo, perícia, PV ou PD também são aplicadas automaticamente (pp. 138–139). Outros efeitos situacionais ficam descritos no cartão e não alteram números até terem uma regra estruturada, para evitar inferências.
- **CA:** `10 + DES + bônus de ficha e proteções equipadas`, conforme p. 80, acrescido da penalidade de -5 por sobrecarga da p. 37. Proteção leve (+5), pesada (+10) e escudo (+2) vêm da tabela de proteção da p. 48. O campo CA e os exemplos de esquiva foram conferidos nas fichas de referência (`docs/references/ficha em branco.xlsx` e `ficha lillian.xlsx`, aba Ficha).
- **Esquiva e Bloqueio:** Esquiva rola os d4 de Reflexos, sem d20, adiciona um d4 e soma o teste à CA. Bloqueio usa somente os d4 de Fortitude, sem d20, e adiciona o teste à RD. Ambos exigem treino; reações defensivas custam PA e podem ocorrer uma vez por rodada (p. 16). O app mostra o resultado para aplicar durante a reação; não inventa um valor fixo de RD.
- **PV/PD atuais e retenção:** valores atuais são editáveis e podem superar o máximo calculado para representar valores temporários. Os controles de ajuste usam ±1 e ±5. PD retidos reduzem o atual e o máximo na mesma quantidade; liberar a retenção recupera apenas o máximo, não o PD atual (duração Retida, p. 105). Dados retidos também são salvos e exportados.
- **Inventário e encantamentos:** o campo peso foi removido; os espaços do livro incluem frações de 0,5 e a mochila de trilha acrescenta três espaços (pp. 37, 48, 51). Presets abrangem as tabelas de equipamentos (pp. 41–54), os itens encantados especiais (pp. 63–64) e os artefatos vermelhos (pp. 65–67), estes cadastrados como itens. Encantamentos verdes sobem um nível, laranjas dois; o item aceita até dois, com ao menos um verde (p. 59). Os verdes estão na p. 60 e os laranjas nas pp. 61–63. A aba Vermelho explica que eles não podem ser aplicados a um item por escolha; artefatos do livro aparecem no catálogo de itens (p. 65).
- **Metadados de habilidades elementais:** CD, custo em PD, custo de ação em PA, nível, alcance, alvo, área, duração e TR ficam em campos próprios e separados da descrição. A etiqueta “Ação” da ficha do livro representa custo de ação, não um segundo campo; os metadados foram conferidos nas pp. 106–117. Fórmula de CD do TR: `10 + nível + DOM` (p. 105).
- **Ataques e dano:** o campo de CD do alvo foi removido. O app apresenta o teste e o dano potencial; o jogador compara o total com a CA do alvo, regra da p. 14. Tipos de dano do livro ficam em uma lista para seleção (pp. 14–15).
- **Ordem das seções e rolagem:** Anotações ficam ao final. O número animado ao rolar perícia, esquiva, bloqueio ou ataque termina mostrando o total do teste; a rolagem customizada mantém o total selecionado visível.
- **Cautela de regra:** fórmulas de outras fontes de bônus e detalhes das trilhas não são inferidos automaticamente de descrições. O usuário deve cadastrar o modificador numérico estruturado quando uma regra conceder bônus mecânico.

## Fórmulas de classe

Para classe com PV base `Bpv`, crescimento `Gpv`, PD base `Bpd`, crescimento `Gpd`, atributos atuais `VIG` e `MEN` e nível `N`, o total é:

- `PV = Bpv + VIG + (N - 1) × (Gpv + VIG) + bônus de PV`.
- `PD = Bpd + MEN + (N - 1) × (Gpd + MEN) + bônus de PD`.

| Classe | PV base | PV/nível | PD base | PD/nível | Fonte |
|---|---:|---:|---:|---:|---|
| Vanguarda | 20 | 6 | 3 | 3 | p. 123 |
| Monge | 18 | 3 | 6 | 3 | p. 124 |
| Atirador | 15 | 2 | 8 | 3 | p. 125 |
| Médico | 12 | 2 | 10 | 4 | p. 126 |
| Estrategista | 10 | 3 | 6 | 4 | p. 127 |
| Aventureiro | 16 | 2 | 8 | 2 | p. 128 |
