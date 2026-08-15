# Arquitetura dos Módulos 1, 2 e 3

## Princípios

- **Offline por construção:** o manifesto não solicita `android.permission.INTERNET`; todo estado é local.
- **Domínio independente:** `:core:model` é Java puro e pode ser testado sem Android.
- **Regras reproduzíveis:** `:core:rules` recebe uma fonte de dados por contrato, permitindo testes com resultados fixos.
- **Combate isolado:** `:core:combat` é Java puro, reutiliza a resolução de d20 e não depende de Android nem da interface.
- **Dependências apontam para o núcleo:** as features conhecem apenas os contratos e componentes de que precisam.
- **Estado explícito:** os objetos de personagem e save são imutáveis; alterações produzem novas instâncias.
- **Incrementos substituíveis:** o `Canvas` atual é uma cena testável, não uma campanha disfarçada. Combate e exploração ganharão módulos próprios.

## Dependências

```mermaid
flowchart TD
    app[":app — composição"]
    menu[":feature:menu"]
    character[":feature:character"]
    game[":feature:game"]
    rulesFeature[":feature:rules"]
    combatFeature[":feature:combat"]
    ui[":core:ui"]
    data[":core:data"]
    rules[":core:rules"]
    combat[":core:combat"]
    model[":core:model"]

    app --> menu
    app --> character
    app --> game
    app --> rulesFeature
    app --> combatFeature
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

## Fluxo do save

1. A criação valida o personagem por `CharacterBuilder`.
2. `SaveGame.newGame` cria o slot principal e a posição inicial.
3. `SQLiteSaveGameRepository` serializa o estado em JSON versionado e o grava em uma transação SQLite.
4. Movimento agenda um autosave curto; o botão Salvar força a gravação imediata.
5. Ao abrir o menu, o repositório restaura o save e habilita Continuar.

O JSON possui `schemaVersion = 1`. Migrações futuras devem manter compatibilidade com saves existentes.

## Limites desta entrega

A cena livre confirma renderização e movimento, mas ainda não representa o sistema de exploração. O combate usa uma arena de treinamento independente, sem obstáculos, iniciativa variável, inventário ou recompensas. A progressão possui cálculo e persistência, mas distribuição de pontos e especializações pertencem ao módulo específico. O banco possui o save mínimo; tabelas de inventário, missões, NPCs e memória do mundo serão acrescentadas quando seus domínios existirem.
