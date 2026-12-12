# Histórico de alterações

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

