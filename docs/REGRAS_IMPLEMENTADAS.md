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
- **Presets do livro:** origens, páginas 81–90; habilidades elementais, páginas 106–117; classes e trilhas, páginas 123–128; caminhos elementais, páginas 129–132; poderes de Andarilho, páginas 133–137; poderes elementais passivos, páginas 94–103. Cada preset tem nome, página e uma entrada própria. Trechos que não aparecem completos no índice offline exibem referência à página em vez de completar texto por inferência.
- **Ataques:** página 14 e ficha preenchida, aba Habilidades. 20 natural dá crítico; em crítico multiplica dados de dano por 2, mas bônus numéricos nem dados extras de habilidades (página 40).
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
