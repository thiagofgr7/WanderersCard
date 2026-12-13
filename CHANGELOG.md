# Histórico de alterações

## 2026-12-13 (categorias, combate e inventário)

- Separados poderes por Classe, Caminho, Origem, Andarilho, Elemental e Personalizado; o filtro elemental respeita o dom do personagem. Complicações agora têm categorias do livro e respeitam o limite de duas.
- Habilidades elementais filtram pelo dom atual, com acesso a todos os dons para Natureza desperta. CD, custo em PD, custo de ação em PA, alcance, alvo, área, duração, nível e TR agora ficam destacados fora da descrição.
- A animação de testes termina mostrando o total da jogada. Efeitos de Calejado, Vitalidade reforçada, Mente blindada, Energia otimizada e Inventário Otimizado, além dos modificadores explícitos de complicações, passaram a atualizar a ficha; os cartões indicam aplicações automáticas.
- PV e PD atuais podem ser editados e exceder o máximo base, com ajustes de ±1 e ±5. Adicionada retenção de PD de acordo com a p. 105: reter reduz atual e máximo; liberar recupera só o máximo.
- CA automática soma Destreza, poderes, proteções/escudo equipados e penalidade de sobrecarga. Esquiva e Bloqueio rolam suas perícias com d4, sem d20 e com os requisitos de treino da p. 16.
- Adicionado catálogo offline de equipamentos, itens encantados especiais e artefatos vermelhos, além de encantamentos verdes e laranjas por categoria. Encantamentos vermelhos não são aplicados a itens; espaços fracionários de 0,5 são preservados.
- Expandido o índice offline do livro para conservar o texto completo das páginas usado na extração dos presets elementais e metadados.
- Removido o peso dos itens, movidas Anotações para o fim da ficha, removido o campo CD do alvo em ataques e adicionados tipos de dano predefinidos.
- Atualizados `PROJECT_BRIEF.md`, `docs/REGRAS_IMPLEMENTADAS.md` e `docs/TESTE_ANDROID.md` com escopo, páginas de referência e roteiro para conferir estes fluxos. Feedback do usuário: o app rodou bem no A54; RAM, CPU, latência e pacote ainda não foram medidos numericamente.
- Verificação local: `:app:assembleDebug` foi tentado, mas o Gradle 9.6 recusou o diretório de trabalho por estar sob `C:\Users\Mané` (erro de validação do caminho com acento). Não foi gerado APK desta revisão; a instalação anterior no A54 continua sendo a referência funcional.

## 2026-12-12 (correções e presets)

- Corrigida a edição de campos inteiros para permitir apagar o conteúdo, manter o cursor e limitar o valor ao sair do campo.
- Corrigidos PV/PD para aplicar Vigor/Mente atuais retroativamente a todos os níveis; atributos do editor agora vão de 0 a 6.
- Separado o catálogo em presets individuais de poderes, trilhas, caminhos e habilidades elementais, com página e metadados. Selecionar origem, caminho ou trilha adiciona o poder correspondente sem duplicação.
- Implementadas as condições e recompensas de despertar para Fogo, Água, Eletricidade, Vento e Natureza, incluindo emoção, subdom, ressonâncias e redução de custo; o +1d4 de Emissão do Vento entra nas rolagens.
- Corrigidas as rolagens para manter o resultado final visível e permitir rolar a tela até ele; a animação termina no d20 realmente rolado.
- Aplicadas fotos redondas e dimensionadas nos cartões da home e na ficha; ajustada a tipografia sans-serif dos títulos com espaçamento maior.
- Adicionado saldo em Lunaris (L$) à aba Itens e à importação/exportação local.
- Atualizados `PROJECT_BRIEF.md`, `docs/REGRAS_IMPLEMENTADAS.md` e `docs/TESTE_ANDROID.md` com requisitos, referências, limitações de extração e fluxos para conferir as correções.
- Verificação desta revisão: `:app:assembleDebug` concluído com sucesso; APK de depuração gerado com 25.087.192 bytes (25,1 MB). A instalação da nova versão ficou pendente porque o ADB não conseguiu iniciar seu serviço nesta sessão. RAM, CPU e latência continuam pendentes de medição no Galaxy A54.

## 2026-12-12 (execução no emulador)

- Ajustado `compileSdk` para Android 17 API 37.1, exigido pelas versões atuais das bibliotecas Android usadas no protótipo; o `targetSdk` continua em API 37.
- Habilitado `android.overridePathCheck` para contornar a validação do AGP que bloqueava caminhos Windows com acentos. A opção experimental permitiu sincronizar e compilar neste computador.
- Corrigido o import de `asImageBitmap` identificado na primeira compilação do editor de personagens.
- Instalada a plataforma Android 37.1. Build concluído com sucesso; APK instalado e tela inicial aberta no emulador `Medium Phone API 37.0`.

## 2026-12-12

- Organizados o livro, o guia de criação e as duas fichas em `docs/references/`.
- Registrado em `PROJECT_BRIEF.md` o escopo completo do app, os limites de desempenho, acessibilidade, requisitos funcionais e referências visuais; `AGENTS.md` mantém essas instruções em conversas futuras do projeto.
- Iniciada a estrutura Android com Kotlin, Compose e Material 3, armazenamento local e conteúdo de regras offline.
- Mapeados os sete atributos, 36 perícias e fórmulas de classe a partir das fichas e do livro; as referências de página ficam documentadas em `docs/REGRAS_IMPLEMENTADAS.md`.
- Implementadas telas iniciais de fichas, rolagens, livro offline, ajustes de acessibilidade e seções de ficha com poderes, habilidades elementais, itens, anotações, complicações e combate.
- Adicionadas importação/exportação textual, persistência JSON local, temas por elemento e cálculos básicos de PV, PD, Burnout e capacidade de itens.
- Atualizada a configuração para usar Kotlin integrado ao AGP 9.5; removido o plugin Kotlin Android separado para compatibilidade.
- Incluídos os scripts e o JAR oficial do Gradle Wrapper 9.6.0; conferido o SHA-256 do JAR e fixado o checksum da distribuição no projeto.
- Adicionada animação breve de faces de dado e efeito sonoro configurável às rolagens customizadas, perícias e ataques.
- Exibida a contagem de itens por nível em comparação com os limites da ficha, com destaque quando excedidos.
- Documentado o estado de protótipo e os passos de teste. Ainda faltam sincronização, compilação e medição de desempenho no Android Studio/emulador.
