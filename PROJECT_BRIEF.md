# WanderersCard — requisitos e referência do projeto

## Objetivo

Criar um app Android de fichas automatizadas para o sistema autoral Wanderers RPG, inicialmente para jogadores. O app deve funcionar totalmente local, sem conta, backend ou sincronização.

## Regras de negócio

1. Todo dado e funcionalidade do app funciona localmente no dispositivo.
2. O tamanho instalado deve ficar abaixo de 1 GB, com meta abaixo de 500 MB.
3. O consumo de RAM deve ficar abaixo de 500 MB, com meta menor, medido em Galaxy A54.
4. O uso de CPU não deve ultrapassar 20% no Galaxy A54 em uso normal.

## Requisitos não funcionais

1. Todas as funcionalidades devem estar a no máximo três toques da tela inicial.
2. Incluir acessibilidade: tema claro/escuro, controle de animações, ajuda contextual, rótulos acessíveis, tamanho de fonte do sistema e controles com contraste adequado.
3. Operações locais devem responder em até 1 segundo no Galaxy A54.
4. A ficha adapta a cor de destaque ao dom: Fogo laranja, Vento verde-água, Água azul, Eletricidade amarelo e Natureza verde.

## Requisitos funcionais

1. Criar personagens com nome, foto, atributos, dom elemental, origem, nível, classe, caminho e anotações (história, personalidade, objetivos etc.).
2. Editar personagens e qualquer característica da ficha.
3. Exportar uma ficha como arquivo de texto local e importar o mesmo formato para criar uma ficha diretamente.
4. Calcular PV, PD e Burnout com nível, atributos, poderes, itens, despertar e complicações; recalcular ao editar os dados.
5. Adicionar poderes de classe, caminho, Andarilho e elementais; criar poderes próprios ou selecionar presets individuais do livro, com origem e página preservadas.
6. Abrir o livro de regras dentro do app, sem abandonar a ficha.
7. Automatizar testes de perícia e ataques, permitindo editar treinamento, dados d4 de bônus e bônus numérico. Exibir resultado e dano de ataques.
8. Ficha: Atributos; Perícias; Poderes; Habilidades elementais; Itens; Complicações; Combate; Rolagens customizadas; Anotações ao final. Poderes e complicações têm filtros por categoria. Poderes elementais e habilidades filtram pelo dom; Natureza desperta pode usar habilidades dos demais dons.
9. Rolagem de dados com animação dinâmica e efeito sonoro configurável.
10. Inventário com presets de equipamentos e itens encantados do livro, encantamentos verdes/laranjas e artefatos vermelhos como itens especiais separados. O limite usa espaços, não peso.
11. CA automática, rolagens de Esquiva e Bloqueio, PV/PD atuais editáveis sem limite pelo máximo base, controles ±1/±5 e PDs retidos segundo a duração retida.
12. Ataques mostram o teste e o dano potencial para comparar com a CA do alvo; tipos de dano têm presets.

## Direção visual

Usar como referência de organização e apresentação, sem copiar marcas ou ativos:
- https://crisordemparanormal.com
- https://rpgpedia.com/ficha/universal/WdbwpaNShnP9VcKSznFo

Adaptar para uso móvel, navegação direta, cartões legíveis e cores elementais.

## Base para as regras

- Livro de regras: `docs/references/Wanderers RPG.pdf`.
- Guia de criação: `docs/references/criação de personagem.pdf`.
- Fichas de referência: planilhas em `docs/references/`.
- Não inferir regras mecânicas a partir de texto narrativo. Registrar a página da fonte junto das fórmulas.
- Testes e medições de tamanho, RAM, CPU e tempo de resposta devem ser feitos em emulador e depois em um Galaxy A54; não declarar metas cumpridas sem medição.
- Resultados de A54 relatados pelo usuário podem ser registrados como avaliação qualitativa, sem substituir medições numéricas de memória, CPU, tamanho e latência.

## Primeira entrega

Priorizar fluxo de personagem local, base real para fórmulas de classe e perícias, editor das seções da ficha, importação/exportação, busca offline de regras, personalização elemental e rolagens. Atualizar este documento e `CHANGELOG.md` a cada mudança.
