# Testar no Android

## Pré-requisitos

1. Instale a versão estável mais recente do Android Studio.
2. Abra o projeto `WanderersCard` e aceite a instalação dos componentes do SDK solicitados pela sincronização do Gradle. O projeto usa AGP 9.5.3, que requer JDK 17 e Gradle 9.6.0; selecione o JDK 17 incluído no Android Studio em **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK**.
3. No Device Manager, crie um emulador de telefone com Android API 35 ou superior e execute-o. Para reproduzir mais de perto o aparelho de referência, escolha uma imagem de telefone com resolução e memória semelhantes ao Galaxy A54.

## Executar

1. Aguarde o Gradle terminar a sincronização. A primeira abertura baixa Gradle e bibliotecas, então o computador precisa de internet. O app não usa internet durante a execução.
2. Selecione o emulador no seletor de dispositivos.
3. Clique em **Run** (triângulo verde) para instalar e abrir `WanderersCard`.
4. Confira criar personagem, editar nome, foto, atributos, dom elemental e anotações; trocar seção; rolar perícias, ataques e dados; buscar uma regra; exportar/importar uma ficha; e alternar tema, animações e sons.

## Conferir as correções recentes

1. Em **Atributos**, digite um número em Vigor ou Mente, apague-o por completo e escreva outro. O cursor deve permanecer no campo até você sair dele. Confirme que todos os atributos ficam entre 0 e 6.
2. Aumente Vigor/Mente depois de avançar o nível. O máximo de PV/PD deve refletir o atributo atual desde o nível 1; compare com a fórmula em `docs/REGRAS_IMPLEMENTADAS.md`.
3. Escolha uma origem e uma trilha. Cada escolha deve inserir seu poder uma única vez na aba **Poderes**. Em **Buscar no livro**, escolha presets individuais e confira nome, página e descrição.
4. Troque entre os cinco dons e confira as condições na seção **Despertar elemental**. Água começa desperta; Eletricidade exige DOM 5 e treino 4 em perícia de dom; Vento requer ressonância com Água; Natureza requer subdom e ressonância com os outros quatro dons.
5. Em **Rolagens**, adicione dados suficientes para a tela ficar maior que o emulador, role e deslize para baixo. O total e os dados devem continuar visíveis depois da animação.
6. Selecione uma foto e volte à home: o retrato deve aparecer centralizado em um círculo de tamanho uniforme. Edite o saldo em L$ em **Itens** e exporte/importa a ficha para conferir que ele foi preservado.

## Medições no Galaxy A54

As metas de até 1 segundo, RAM menor que 500 MB, CPU abaixo de 20% e pacote abaixo de 500 MB são requisitos, não resultados medidos. No emulador, primeiro confira o funcionamento e a fluidez. Quando houver um A54 disponível, repita os fluxos com Android Studio Profiler e registre tamanho de APK, pico de memória, CPU durante rolagens e tempo de salvamento/carregamento aqui.

## Estado de verificação

Em 2026-12-12, a revisão atual concluiu `:app:assembleDebug` com sucesso. O APK de depuração tem 25.087.192 bytes (25,1 MB) e está em `app/build/outputs/apk/debug/app-debug.apk`. A tentativa de instalar esta revisão pelo ADB não avançou porque o serviço ADB não iniciou; use **Run** no Android Studio para instalar no emulador. A instalação e abertura mencionadas abaixo correspondem à revisão anterior.

Em 2026-12-12, o Android Studio sincronizou o projeto, concluiu `assembleDebug`, instalou o APK e abriu a tela inicial no emulador `Medium Phone API 37.0` (Android 17 / API 37). O SDK Platform 37.1 também foi instalado para o `compileSdk` do projeto. Como o caminho do Windows contém acento, `gradle.properties` ativa `android.overridePathCheck`; a opção é experimental e pode ser removida se o projeto for movido para um caminho sem caracteres não ASCII.

Esta verificação cobre a compilação, instalação e abertura inicial. Ainda não foram conferidos todos os fluxos da ficha nem medidas de desempenho. Para continuar: toque em **Novo personagem** ou **Criar personagem**, explore as seções da ficha e depois use as abas inferiores **Rolagens**, **Regras** e **Ajustes**. Crie um personagem de teste antes de experimentar edição, exportação e importação.
