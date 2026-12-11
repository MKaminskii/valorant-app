# Valorant Agentes

Aplicativo Android para consultar os agentes de **Valorant**: a função de cada um, a biografia e as habilidades de cada tecla (C, Q, E e X).

Projeto individual da disciplina de Programação Mobile (AC322B), etapa **Final: Jetpack Compose**. Os dados vêm da [Valorant API](https://valorant-api.com), uma API pública e gratuita que **não exige chave nem cadastro**. A entrega da etapa Parcial (Android Views e Intent) está preservada na tag [`etapa-1`](../../tree/etapa-1).

## Telas

O app tem uma única Activity (`MainActivity`) e três telas em Compose, ligadas pelo Navigation 3:

1. **Lista de agentes** (`AgentsScreen`): os agentes em ordem alfabética, cada um com o ícone sobre a cor dele, a função e o número de habilidades. Os chips do topo filtram a lista por função, e puxar a lista para baixo recarrega os dados da API.
2. **Detalhe do agente** (`AgentDetailScreen`): retrato sobre a arte de fundo oficial, função, nome real, tags, biografia, descrição da função e as habilidades. Tocar numa habilidade abre a tela 3.
3. **Detalhe da habilidade** (`AbilityDetailScreen`): ícone, tecla, tipo (básica, de assinatura ou ultimate) e descrição. A lista "Outras habilidades" troca a habilidade mostrada sem sair da tela.

## Pré-requisitos

- **Android Studio** com suporte ao Android Gradle Plugin 9.3 (a mesma versão usada nas aulas).
- **Android SDK** com a plataforma **API 37**. O Android Studio oferece instalar o que faltar ao sincronizar o projeto.
- **JDK 25**. A toolchain do Gradle baixa sozinha, pelo plugin foojay, se não estiver instalado.
- Um emulador ou dispositivo com **Android 13 (API 33)** ou superior, **com acesso à internet**.

Nenhuma chave de API, senha ou arquivo `secrets.properties` é necessário.

## Como compilar e executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/MKaminskii/valorant-app.git
   ```
2. Abra a pasta no Android Studio e aguarde o Gradle sincronizar.
3. Execute a configuração `app` no emulador ou dispositivo.

Pela linha de comando, com o Android SDK configurado (`ANDROID_HOME` ou `sdk.dir` no `local.properties`):

```bash
./gradlew assembleDebug        # gera app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # roda os testes da leitura do JSON
```

### Pasta sem acentos

Prefira clonar numa pasta cujo caminho não tenha acentos nem outros caracteres especiais, como `C:\Projetos\valorant-app`. No Windows, pastas como `Área de Trabalho` ou um usuário com acento no nome (`C:\Users\João`) causam problemas no Android Gradle Plugin:

- **Compilar e executar o app** funciona em qualquer pasta: o `gradle.properties` já traz `android.overridePathCheck=true`, que desliga a verificação de caminho do plugin.
- **Rodar os testes unitários** (`testDebugUnitTest`) falha com `ClassNotFoundException` num caminho com acentos. Nesse caso, clone o projeto numa pasta sem acentos.

### Sem internet

A primeira abertura precisa de internet. Depois de carregar uma vez, o app salva a resposta da API e, se a conexão cair, mostra esses dados com o aviso "Sem conexão: mostrando os dados salvos no último acesso". Sem internet e sem dados salvos, a tela mostra o erro com o botão **Tentar novamente**.

## Itens da avaliação

| Item | Onde |
|---|---|
| 3 telas conectadas, toda a interface em Compose, sem layouts XML | `ui/agents/AgentsScreen.kt`, `ui/detail/AgentDetailScreen.kt` e `ui/ability/AbilityDetailScreen.kt`. Não existe a pasta `res/layout`: os únicos XML são de valores (`strings.xml`, tema da janela), ícones vetoriais e o manifest |
| `LazyColumn` / `LazyRow` | `LazyColumn` na lista de agentes; `LazyRow` nos chips de função, nas tags e nas listas de habilidades |
| `ViewModel` gerenciando o estado e as ações do usuário | `AgentsViewModel` (filtrar por função, recarregar, tentar de novo), `AgentDetailViewModel` (tentar de novo) e `AbilityDetailViewModel` (trocar de habilidade, tentar de novo). Cada um expõe um `StateFlow` lido pela tela com `collectAsStateWithLifecycle()` |
| Operação assíncrona com coroutines | `AgentRepository.getAgents()` é `suspend`: faz a requisição com Retrofit e lê/grava o cache em `Dispatchers.IO`. Os ViewModels chamam o repositório dentro de `viewModelScope.launch`. Um `Mutex` evita requisições duplicadas e um novo carregamento cancela o anterior |
| Feedback para cada estado | Carregando (`LoadingState`), erro com o motivo e "Tentar novamente" (`ErrorState`: sem internet, erro HTTP ou JSON inválido), lista vazia (filtro sem resultados, com o botão "Ver todos os agentes"), sucesso, atualizando (indicador do pull-to-refresh) e dados offline (`OfflineBanner`). As telas de detalhe também tratam "agente não encontrado" e "habilidade não encontrada" |
| Navigation 3 em uma única `Activity` | `navigation/ValorantNavDisplay.kt`: `rememberNavBackStack`, `NavDisplay` e `entryProvider`. As chaves de `navigation/Routes.kt` levam os argumentos (`agentId`, `slot`). Com `rememberViewModelStoreNavEntryDecorator`, cada tela da pilha tem os seus próprios ViewModels |
| Valores opcionais (`String?`, `Int?`) | Os DTOs aceitam qualquer campo ausente ou nulo. `AgentMapper.kt` transforma textos vazios em `null` e descarta habilidades sem tecla ou sem nome. Na tela: sem função aparece "Sem função", sem nome real aparece "Nome real não revelado", sem tags a linha some, sem cor ou com cor inválida usa a cor do tema, sem ícone ou com imagem que falhou aparece a inicial do nome, e sem retrato aparece o avatar |
| `kotlinx.serialization` | `data/remote/dto/AgentDtos.kt` (`@Serializable`) lê o JSON da API pelo conversor do Retrofit. `AgentRepository` usa `encodeToString` e `decodeFromString` para o cache em arquivo. As chaves de navegação também são `@Serializable`. `AgentMapperTest` testa a leitura |
| **Obrigatório:** dados sensíveis fora do repositório | A Valorant API não usa chave nem senha, então não existe credencial no código nem no histórico. `secrets.properties` está no `.gitignore` por precaução |
| **Obrigatório:** dados sensíveis fora dos logs | O app não escreve nada no Logcat (nenhum `Log.*`) e o OkHttp não tem interceptor de log, então nem requisições nem respostas aparecem nos logs |

## Arquitetura

```
app/src/main/java/com/mkaminskii/valorantagents/
├── MainActivity.kt          # única Activity: tema + NavDisplay
├── ValorantApplication.kt   # cria o AppContainer
├── AppContainer.kt          # dependências: Json, OkHttp, Retrofit, AgentRepository
├── model/                   # modelos imutáveis usados pelas telas (Agent, AgentRole, Ability)
├── data/
│   ├── AgentRepository.kt   # API + cache em arquivo + cache em memória
│   ├── LoadError.kt         # motivos de falha (rede, HTTP, JSON inválido)
│   ├── AgentLore.kt         # nomes reais (não existem na API)
│   └── remote/              # ValorantApi (Retrofit), DTOs @Serializable e o mapper DTO → modelo
├── navigation/              # chaves (Routes.kt) e NavDisplay
└── ui/
    ├── agents/              # tela 1: AgentsScreen + AgentsViewModel
    ├── detail/              # tela 2: AgentDetailScreen + AgentDetailViewModel
    ├── ability/             # tela 3: AbilityDetailScreen + AbilityDetailViewModel
    ├── components/          # avatar, selos, cartão de habilidade, estados de loading/erro/vazio
    └── theme/               # cores e tipografia do Material 3
```

O fluxo de dados vai numa direção só: a tela envia as ações do usuário ao ViewModel; o ViewModel chama o repositório numa coroutine e publica um novo estado no `StateFlow`; a tela se redesenha a partir desse estado. O repositório guarda a lista em memória, então as telas 2 e 3 reaproveitam os dados já baixados pela tela 1 sem fazer outra requisição.

## Bibliotecas externas

| Biblioteca | Uso |
|---|---|
| Jetpack Compose (BOM 2026.02.01) e Material 3 | Toda a interface |
| AndroidX Activity Compose | `setContent` e edge-to-edge na `MainActivity` |
| AndroidX Lifecycle (ViewModel Compose, Runtime Compose, ViewModel Navigation3) | ViewModels por tela e coleta do estado respeitando o ciclo de vida |
| AndroidX Navigation 3 | Navegação entre as telas numa única Activity |
| kotlinx.serialization | Leitura do JSON da API, cache em arquivo e chaves de navegação |
| Retrofit + OkHttp | Requisições HTTP à Valorant API |
| Coil 3 | Carregamento das imagens dos agentes e das habilidades pela URL |

As versões ficam em `gradle/libs.versions.toml`. Elas foram escolhidas para funcionar com o Kotlin 2.2.10 que vem junto com o AGP 9.3.1.
