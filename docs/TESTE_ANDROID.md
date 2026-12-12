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

## Medições no Galaxy A54

As metas de até 1 segundo, RAM menor que 500 MB, CPU abaixo de 20% e pacote abaixo de 500 MB são requisitos, não resultados medidos. No emulador, primeiro confira o funcionamento e a fluidez. Quando houver um A54 disponível, repita os fluxos com Android Studio Profiler e registre tamanho de APK, pico de memória, CPU durante rolagens e tempo de salvamento/carregamento aqui.

## Estado de verificação

O ambiente de autoria usado para gerar os arquivos não tem JDK, Android SDK, ADB ou Gradle instalados; por isso ainda não há APK nem execução em emulador. A sincronização e a primeira instalação precisam ser feitas no Android Studio do computador do usuário.

