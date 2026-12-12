# Tecnologias e decisões iniciais

**Data:** 2026-12-12  
**Status:** proposta inicial aceita para orientar o MVP

## Plataforma

**Android nativo com Kotlin.** O primeiro lançamento é somente Android, então uma base nativa reduz camadas e permite usar diretamente as ferramentas e componentes da plataforma.

## Interface

**Jetpack Compose + Material 3.** Interface declarativa em Kotlin, adequada para telas de ficha que mudam conforme atributos, recursos e escolhas do personagem.

## Estado e lógica de apresentação

**ViewModel + StateFlow + coroutines.** A tela observa um estado explícito da ficha. Cálculos de regra devem ficar em lógica de domínio independente da interface, para que a apresentação não seja a fonte das regras.

## Persistência

**Room, inicialmente local e offline.** A primeira versão para jogadores pode salvar personagens no aparelho sem depender de conta ou servidor. O formato de dados deve permitir evolução e migrações; sincronização não faz parte da primeira etapa.

## Build e dependências

**Gradle com Kotlin DSL.** Versões concretas de Android Gradle Plugin, Kotlin e bibliotecas serão fixadas ao gerar o projeto Android, evitando declarar números sem validar a compatibilidade do ambiente.

## Escopo e ressalvas

- Sem backend, login ou sincronização na primeira versão.
- O desenho do modelo de personagem depende da leitura das regras e das fichas existentes.
- Fórmulas devem ser documentadas com a referência da regra e exemplos antes de serem codificadas.
- Uma troca de tecnologia pode ser feita se o mapeamento das regras ou uma necessidade real do produto justificar; a decisão deve ser registrada aqui e no `CHANGELOG.md`.
