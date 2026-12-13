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

## Conferir as correções de 2026-12-13

1. Em **Poderes**, use os filtros Classe, Caminho, Origem, Andarilho e Elemental. Troque o dom e confirme que poderes/habilidades de outros elementos somem. Ao despertar Natureza, as habilidades dos demais dons também devem aparecer.
2. Em **Complicações**, confira Deficiências, Condições crônicas e Traços de personalidade. Adicione duas e confirme que a terceira fica bloqueada. Edite atributo/perícia e confira as penalidades automáticas.
3. Na biblioteca de habilidades elementais, confira que CD, custo PD, custo de ação PA, alcance, alvo/área, duração e TR aparecem separados da descrição. O custo de ação não deve duplicar como um campo “Ação”. Confira os metadados nas pp. 106–117.
4. Role uma perícia e um ataque. Durante a animação, o número final deve ser o total do teste. No ataque, compare o teste com a CA do alvo; o app mostra o dano potencial sem campo de CD do alvo.
5. Escolha Calejado e depois Vitalidade reforçada, Mente blindada, Energia otimizada e Inventário Otimizado. Os cartões devem exibir o marcador automático e atualizar PV, PD, perícias ou espaços conforme as páginas 81 e 133–134.
6. Edite PV/PD diretamente, use -1/+1 e -5/+5, e digite PV temporário acima do máximo. Retenha 1 e 5 PDs, depois libere: o máximo deve ser devolvido sem restaurar os PD atuais (p. 105).
7. Em **Defesas**, confirme CA com proteção/escudo equipados. Faça Esquiva com Reflexos treinado (d4 extra, sem d20) e Bloqueio com Fortitude treinada (somente d4). Desmarque o treino e confira que cada reação fica indisponível. Regras na p. 16; CA nas pp. 14 e 80.
8. Em **Itens**, confira que não existe campo de peso, que espaços de 0,5 e a mochila (+3 espaços) funcionam, e que as três proteções mudam a CA quando equipadas.
9. Selecione encantamentos verdes e laranjas. O app deve impedir mais de dois, laranja sem verde, e dois laranjas. A aba Vermelho explica a regra; os artefatos vermelhos e itens encantados especiais aparecem separadamente como presets de item (pp. 59–67).
10. Na lista de ataques, confira os presets de tipo de dano. Nas abas da ficha, confirme que **Anotações** é a última seção.

## Medições no Galaxy A54

As metas de até 1 segundo, RAM menor que 500 MB, CPU abaixo de 20% e pacote abaixo de 500 MB são requisitos, não resultados medidos. O usuário informou que o app funcionou bem no Galaxy A54, sem valores instrumentados. Para medir as metas, repita os fluxos com Android Studio Profiler e registre tamanho de APK, pico de memória, CPU durante rolagens e tempo de salvamento/carregamento aqui.

## Estado de verificação

Em 2026-12-13, `:app:assembleDebug` não concluiu nesta cópia de trabalho: o Gradle 9.6 rejeitou o caminho do projeto por estar sob `C:\Users\Mané`. Esta revisão ainda não gerou APK. Abra a cópia sincronizada do repositório em um caminho Windows sem acentos, sincronize o Gradle e use **Run** para instalar e validar os fluxos acima.

Em 2026-12-12, uma revisão anterior concluiu `:app:assembleDebug` com sucesso. O APK de depuração tinha 25.087.192 bytes (25,1 MB); essa medição não representa a revisão de 2026-12-13. A tentativa de instalação daquela revisão pelo ADB não avançou porque o serviço ADB não iniciou; use **Run** no Android Studio para instalar no emulador.

Em 2026-12-12, o Android Studio sincronizou o projeto, concluiu `assembleDebug`, instalou o APK e abriu a tela inicial no emulador `Medium Phone API 37.0` (Android 17 / API 37). O SDK Platform 37.1 também foi instalado para o `compileSdk` do projeto. Como o caminho do Windows contém acento, `gradle.properties` ativa `android.overridePathCheck`; a opção é experimental e pode ser removida se o projeto for movido para um caminho sem caracteres não ASCII.

Esta verificação cobre a compilação, instalação e abertura inicial. Ainda não foram conferidos todos os fluxos da ficha nem medidas de desempenho. Para continuar: toque em **Novo personagem** ou **Criar personagem**, explore as seções da ficha e depois use as abas inferiores **Rolagens**, **Regras** e **Ajustes**. Crie um personagem de teste antes de experimentar edição, exportação e importação.
