# WanderersCard

App Android local de fichas automatizadas para Wanderers RPG.

## Estado

Protótipo Android para jogadores, com ficha local, filtros de poderes e elementos, cálculos de status e defesa, inventário com presets, rolagens e consulta offline do livro. O usuário confirmou funcionamento qualitativo no Galaxy A54; esta revisão precisa ser compilada e os novos fluxos conferidos no emulador. Requisitos e instruções permanentes estão em [PROJECT_BRIEF.md](PROJECT_BRIEF.md); regras e teste ficam em [docs/REGRAS_IMPLEMENTADAS.md](docs/REGRAS_IMPLEMENTADAS.md) e [docs/TESTE_ANDROID.md](docs/TESTE_ANDROID.md).

## Tecnologias

- Kotlin + Jetpack Compose + Material 3.
- Armazenamento em arquivo JSON privado do app, sem serviços remotos; o mesmo formato permite exportar/importar fichas em texto.
- Livro e índice de busca offline empacotados no app.
- Android Gradle Plugin 9.5.3, Gradle 9.6.0, Compose Compiler plugin 2.2.10 e Compose BOM 2026.12.00. O AGP 9.5 integra suporte a Kotlin.

## Materiais

Os PDFs e planilhas ficam em [docs/references](docs/references). O livro também está nos assets para consulta sem rede. A cada alteração, atualize `CHANGELOG.md` e a documentação afetada.

## Abrir no Android Studio

Abra a pasta do projeto no Android Studio, instale o SDK indicado pelo Gradle se solicitado, sincronize e inicie um emulador. Instruções detalhadas serão mantidas em [docs/TESTE_ANDROID.md](docs/TESTE_ANDROID.md).
