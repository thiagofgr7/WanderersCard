# WanderersCard

Aplicativo Android de fichas automatizadas para o sistema autoral Wanderers RPG. A primeira versão será voltada aos jogadores e priorizará a criação e o acompanhamento de personagens.

## Estado do projeto

Em planejamento. As regras e fichas de referência estão na raiz do repositório. A definição do MVP será feita a partir desses materiais.

## Tecnologias iniciais

- Kotlin
- Android nativo com Jetpack Compose e Material 3
- ViewModel, StateFlow e coroutines para estado e operações assíncronas
- Room para persistência local
- Gradle com Kotlin DSL

A decisão e seus limites estão em [docs/TECNOLOGIAS.md](docs/TECNOLOGIAS.md). A arquitetura pode ser ajustada quando os fluxos e cálculos das fichas forem mapeados.

## Documentação e histórico

Toda alteração de código, regra, configuração ou documentação deve atualizar o `CHANGELOG.md` na mesma mudança. Decisões técnicas relevantes serão registradas em `docs/`.

## Materiais de referência

Os PDFs e planilhas incluídos neste repositório são materiais de referência do sistema e das fichas. Antes de implementar qualquer cálculo, as regras devem ser conferidas nesses materiais e eventuais ambiguidades registradas para decisão.
