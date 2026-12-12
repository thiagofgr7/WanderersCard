# Tecnologias e decisões do protótipo

**Data:** 2026-12-12  
**Status:** adotadas para o primeiro protótipo Android; compilação e primeira abertura validadas no emulador em 2026-12-12.

## Plataforma e interface

**Android nativo com Kotlin, Jetpack Compose e Material 3.** A primeira entrega é somente para Android. A interface Compose atende navegação por abas, fichas e temas de dom elemental.

## Estado e regras

Modelos e fórmulas ficam em Kotlin puro no pacote `domain`. A interface mantém o estado enquanto está aberta e persiste a lista de personagens localmente. Esta primeira versão ainda não usa ViewModel/StateFlow; essa camada pode ser acrescentada se o fluxo de telas crescer.

## Persistência

**JSON no armazenamento privado do app.** É local e não solicita permissão para navegar pelos arquivos do aparelho. O compartilhamento usa um arquivo `.txt` com JSON versionado. O formato salvo inclui `schema: 1`; futuras mudanças de estrutura precisarão de migração. Room pode ser reconsiderado quando filtros e volume justificarem um banco relacional.

## Build e versões

Gradle com Kotlin DSL e Wrapper oficial. O protótipo fixa Android Gradle Plugin 9.5.3, Gradle 9.6.0, Compose Compiler plugin 2.2.10 e Compose BOM 2026.12.00. O AGP 9.5 integra Kotlin e por isso não aplicamos `kotlin-android` separadamente. O Wrapper usa checksum SHA-256 da distribuição Gradle 9.6.0. O AGP 9.5 requer JDK 17 e suporta até API 37.1. `compileSdk` usa Android 17 API 37.1 para atender à validação das bibliotecas, enquanto `targetSdk` permanece em 37. Como o caminho local no Windows contém acento, `gradle.properties` ativa a opção experimental `android.overridePathCheck`; ela permitiu sincronizar e compilar neste computador. Remova-a se o projeto for movido para um caminho sem caracteres não ASCII.

## Conteúdo offline

O livro está empacotado em `app/src/main/assets/`; um índice de texto por página permite busca sem rede. O PDF original, o guia de criação e as planilhas ficam organizados em `docs/references/`.

## Escopo e limites

- Sem permissão de internet, backend, login ou sincronização na primeira versão.
- O protótipo compilou e abriu no emulador `Medium Phone API 37.0`; fluxos completos e desempenho ainda não foram medidos. Tamanho instalado, RAM, CPU e tempos de resposta continuam como metas, não medições confirmadas.
- Fórmulas e referências mapeadas estão em [REGRAS_IMPLEMENTADAS.md](REGRAS_IMPLEMENTADAS.md); regras mais complexas ainda precisam ser conferidas durante o uso.
- Toda mudança de tecnologia ou comportamento deve ser registrada aqui e em `CHANGELOG.md`.

