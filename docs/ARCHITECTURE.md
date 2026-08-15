# Arquitetura dos Módulos 1, 2, 3 e 4

## Princípios

- **Offline por construção:** o manifesto não solicita `android.permission.INTERNET`; todo estado é local.
- **Domínio independente:** `:core:model` é Java puro e pode ser testado sem Android.
- **Regras reproduzíveis:** `:core:rules` recebe uma fonte de dados por contrato, permitindo testes com resultados fixos.
- **Combate isolado:** `:core:combat` é Java puro, reutiliza a resolução de d20 e não depende de Android nem da interface.
- **Exploração isolada:** `:core:exploration` é Java puro; mapa, viagem e eventos não dependem de Android nem de conteúdo narrativo.
- **Dependências apontam para o núcleo:** as features conhecem apenas os contratos e componentes de que precisam.
- **Estado explícito:** os objetos de personagem e save são imutáveis; alterações produzem novas instâncias.
- **Incrementos substituíveis:** arena e mapa são sistemas testáveis, não uma campanha disfarçada; conteúdo narrativo será conectado depois.

## Dependências

```mermaid
flowchart TD
    app[":app — composição"]
    menu[":feature:menu"]
    character[":feature:character"]
    game[":feature:game"]
    rulesFeature[":feature:rules"]
    combatFeature[":feature:combat"]
    explorationFeature[":feature:exploration"]
    ui[":core:ui"]
    data[":core:data"]
    rules[":core:rules"]
    combat[":core:combat"]
    exploration[":core:exploration"]
    model[":core:model"]

    app --> menu
    app --> character
    app --> game
    app --> rulesFeature
    app --> combatFeature
    app --> explorationFeature
    app --> data
    app --> rules
    menu --> ui
    character --> ui
    character --> model
    game --> ui
    game --> model
    rulesFeature --> ui
    rulesFeature --> rules
    combatFeature --> combat
    combatFeature --> ui
    combat --> rules
    combat --> model
    explorationFeature --> exploration
    explorationFeature --> ui
    exploration --> rules
    exploration --> model
    rules --> model
    ui --> model
    data --> model
```

`MainActivity` funciona como composição e roteador. Ela não contém regras de personagem nem cálculos de teste: apenas coordena telas, executor de armazenamento e o save ativo.

## Fluxo de um teste de ação

1. `RulesScreen` reúne habilidade, dificuldade, qualidade do equipamento e condições.
2. `ActionCheckRequest` copia e valida todos os parâmetros.
3. `RuleEngine` consulta o atributo efetivo e o treinamento no personagem.
4. A fonte `DiceRoller` fornece o resultado do d20.
5. `ActionCheckResult` devolve resultado, margem e lista completa de modificadores.

A interface usa `RandomDiceRoller`; os testes injetam valores fixos ou sementes conhecidas. Assim, aleatoriedade não torna a suíte instável.

## Fluxo do combate

1. `CombatScenarioFactory` transforma atributos e habilidades do personagem em estatísticas de combate e cria a arena de treinamento.
2. `CombatScreen` envia movimento, habilidade ou fim de turno ao `CombatEngine`.
3. O motor valida ações, alcance, ocupação, energia e alvo antes de alterar o estado.
4. Ataques usam d20 e a mesma classificação de críticos de `RuleEngine`; o dano usa o dado da arma ou habilidade.
5. No turno inimigo, os estados são processados e a IA escolhe entre ataque adjacente, ataque à distância e aproximação.
6. `CombatCanvasView` apenas desenha o estado atual e encaminha a célula tocada para seleção.

A arena é recriada ao entrar ou reiniciar o treinamento. Seus pontos de vida, energia e inimigos não são gravados no save nesta entrega; essa separação evita antecipar memória de mundo, inventário e campanha.

## Fluxo da exploração

1. `ExplorationWorldFactory` monta o mapa estático de 12 por 8, suas quatro regiões, terrenos, locais e tabelas de eventos.
2. `ExplorationEngine` recebe o progresso salvo e valida movimento cardinal, bordas e terreno intransponível.
3. Uma viagem válida soma as horas do terreno, marca a célula visitada e descobre o local presente nela.
4. `TravelEventTable` usa d6 injetável para decidir e selecionar um evento da região de destino.
5. `ExplorationScreen` apresenta status, inspeção, descobertas e histórico; `ExplorationMapView` apenas desenha e traduz toques em células.
6. Cada mudança produz um novo `ExplorationProgress`, integrado ao autosave por `MainActivity`.

Os eventos desta etapa são sinais de viagem, sem escolhas ou consequências mecânicas. Isso mantém o mapa independente do motor narrativo do próximo módulo.

## Fluxo do save

1. A criação valida o personagem por `CharacterBuilder`.
2. `SaveGame.newGame` cria o slot principal, a posição da cena e o progresso inicial de exploração.
3. `SQLiteSaveGameRepository` serializa o estado em JSON versionado e o grava em uma transação SQLite.
4. Movimento agenda um autosave curto; o botão Salvar força a gravação imediata.
5. Ao abrir o menu, o repositório restaura o save e habilita Continuar.

O JSON possui `schemaVersion = 2`. O leitor continua aceitando `schemaVersion = 1` e cria um progresso inicial de exploração a partir da posição antiga, sem apagar o personagem. O codec usa Gson tanto no Android quanto nos testes JVM; uma fixture legada verifica a migração completa em cada execução da CI.

## Limites desta entrega

O mapa possui locais examináveis, mas não interiores navegáveis, missões, recompensas nem encontros conectados ao combate. Os eventos são apenas registros de viagem. O combate continua como arena de treinamento independente. Tabelas de inventário, missões, NPCs e memória do mundo serão acrescentadas quando seus domínios existirem.
