# Regras já mapeadas para o app

As páginas abaixo referem-se à numeração impressa no PDF `docs/references/Wanderers RPG.pdf`.

- **Atributos:** Força (FOR), Destreza (DES), Vigor (VIG), Carisma (CAR), Mente (MEN), Inteligência (INT) e Dom (DOM); planilha `ficha lillian.xlsx`, aba Ficha, linhas 3–9.
- **Testes:** página 1: d20 + um d4 por grau de perícia + atributo. O treinamento vai de 0 a 4 (página 10). O d20 natural 20 é sucesso crítico e natural 1 é falha crítica (página 2). Perícias marcadas `*` sem treino sofrem -5; perícias `#` sofrem -2 quando sobrecarregado (página 10).
- **Perícias:** 36 nomes e atributos base transcritos da ficha (páginas 10–12 e aba Ficha da planilha em branco).
- **Inventário:** máximo de espaços = 5 × Força + 5, exceto Força -1 dá 3 espaços (fórmula na planilha da ficha, aba Ficha, E43). Limites de itens por nível estão na página 38 (níveis de item 0, 1, 3, 6 e 10).
- **Classe de Armadura:** 10 + Destreza + bônus, página 14.
- **PV/PD por classe e nível 1:** livro páginas 123–128. O crescimento de nível usa os valores “por nível” descritos para a classe. O app registra bônus fixos separados por origem (poderes, itens, despertar, complicações) e calcula os totais automaticamente.
- **Burnout:** página 94. Dom do fogo começa com 0; ganha 1 ao subir de nível ou passar por emoção negativa intensa; ao chegar a 5 desperta. O despertar recebe +1d12 PV e +2d8 PD máximos permanentes e reduz o custo de habilidades em 1 PD (mínimo de 1).
- **Ataques:** página 14 e ficha preenchida, aba Habilidades. 20 natural dá crítico; em crítico multiplica dados de dano por 2, mas não bônus numéricos nem dados extras de habilidades (página 40).
- **Cautela de regra:** fórmulas de outras fontes de bônus e detalhes das trilhas não são inferidos automaticamente de descrições. O usuário deve cadastrar o modificador numérico estruturado quando uma regra conceder bônus mecânico.

## Fórmulas de classe

Para classe com PV base `Bpv`, PV inicial `VIG inicial`, crescimento `Gpv`, PD base `Bpd`, PD inicial `MEN inicial` e crescimento `Gpd`, o total no nível `N` é:

- `PV = Bpv + VIG inicial + (N - 1) × (Gpv + VIG atual) + bônus de PV`.
- `PD = Bpd + MEN inicial + (N - 1) × (Gpd + MEN atual) + bônus de PD`.

| Classe | PV base | PV/nível | PD base | PD/nível | Fonte |
|---|---:|---:|---:|---:|---|
| Vanguarda | 20 | 6 | 3 | 3 | p. 123 |
| Monge | 18 | 3 | 6 | 3 | p. 124 |
| Atirador | 15 | 2 | 8 | 3 | p. 125 |
| Médico | 12 | 2 | 10 | 4 | p. 126 |
| Estrategista | 10 | 3 | 6 | 4 | p. 127 |
| Aventureiro | 16 | 2 | 8 | 2 | p. 128 |

