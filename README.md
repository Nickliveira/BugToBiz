# BugToBiz

O BugToBiz é um app que reúne problemas do dia a dia de pequenos negócios e sugere uma ideia de app para resolver cada um. Criado por Nicolas Oliveira - RA 838094

## Pré-requisitos

- Android Studio atualizado (usei o JDK que já vem com ele, versão 25)
- Android SDK 37
- Emulador ou celular com Android 13 (API 33) ou mais novo
- Internet no emulador/celular, porque as ideias são baixadas do GitHub

O projeto não usa nenhuma chave de API ou senha, então não precisa configurar nada além disso.

## Como rodar

1. Abra o Android Studio, clique em **Open** e escolha a pasta `BugToBiz` (a que tem o `settings.gradle.kts`).
2. Espere o Gradle sincronizar. Na primeira vez ele baixa as dependências, então demora um pouco.
3. Se pedir, instale o SDK 37 pelo próprio Android Studio.
4. Escolha o emulador e clique em **Run**.

## Telas

- **Mural:** lista todas as ideias, com filtro por categoria no topo. O ícone de marcador mostra quantas estão em investigação, e o botão de atualizar baixa o catálogo de novo.
- **Detalhes:** mostra o problema, a ideia de solução, o que teria na primeira versão, o prazo estimado e uma observação (quando tiver). O botão "Quero investigar" adiciona ou remove a ideia da lista.
- **Minhas investigações:** mostra só as ideias marcadas e soma os prazos. Dá para remover uma ideia direto por aqui.

Enquanto o catálogo está sendo baixado aparece um indicador de carregamento. Se der erro (sem internet, servidor fora do ar ou JSON quebrado), aparece uma mensagem explicando o que aconteceu e um botão para tentar de novo.

Um jeito fácil de ver o erro é ligar o modo avião e tocar em atualizar.

## Como o código está organizado

Separei o projeto em pacotes:

- `data`: download do JSON e o `OpportunityRepository`, que guarda o catálogo e as ideias marcadas
- `model`: as classes de dados usadas no app
- `di`: o `AppContainer`, onde crio as dependências (uma injeção de dependência feita à mão)
- `ui`: as telas, os ViewModels, a navegação, o tema e os componentes reutilizáveis

Cada tela tem seu próprio ViewModel. Quando a tela abre, o ViewModel pede o catálogo para o repositório dentro de uma coroutine. O repositório baixa o JSON com Ktor, converte com kotlinx.serialization e guarda o resultado num `StateFlow`. As três telas observam esse mesmo `StateFlow`, então se eu marco uma ideia nos detalhes, o mural e a lista de investigações já aparecem atualizados quando volto.

Os estados de cada tela (carregando, erro, vazio e sucesso) ficam numa `sealed interface` chamada `UiState`, e o componente `UiStateContent` decide o que desenhar em cada caso. Assim não precisei repetir essa lógica nas três telas.

As ideias ficam no arquivo [`data/opportunities.json`](data/opportunities.json), neste próprio repositório. O app lê a versão que está na branch `main`, então para adicionar ou mudar uma ideia basta editar esse arquivo, sem precisar gerar o app de novo.

## Testes

Escrevi alguns testes unitários em `app/src/test`: um conjunto confere a leitura do JSON (com e sem os campos opcionais, com campo faltando etc.) e outro confere o repositório (sucesso, falta de internet, JSON inválido e marcar/desmarcar ideias).

## Bibliotecas

- Jetpack Compose com Material 3
- Navigation 3
- Lifecycle (ViewModel e coleta de estado no Compose)
- Ktor Client, para a requisição HTTP
- kotlinx.serialization, para o JSON
- JUnit e kotlinx-coroutines-test, nos testes

## Observações

As ideias marcadas ficam só na memória enquanto o app está aberto. Se fechar o app, a lista começa vazia de novo. Os negócios e problemas do catálogo são exemplos fictícios.

## Recursos

* [Design App Figma](https://www.figma.com/design/A2dMR6mhVIjK2BTMvDIpP0/BugToBiz-%25E2%2580%2594-Parcial?node-id=0-1&p=f&t=h2bzEzhzRythC9Ls-0)
