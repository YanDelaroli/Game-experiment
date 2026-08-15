# Arquitetura do Módulo 1

## Princípios

- **Offline por construção:** o manifesto não solicita `android.permission.INTERNET`; todo estado é local.
- **Domínio independente:** `:core:model` é Java puro e pode ser testado sem Android.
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
    ui[":core:ui"]
    data[":core:data"]
    model[":core:model"]

    app --> menu
    app --> character
    app --> game
    app --> data
    menu --> ui
    character --> ui
    character --> model
    game --> ui
    game --> model
    ui --> model
    data --> model
```

`MainActivity` funciona como composição e roteador nesta primeira entrega. Ela não contém regras de personagem: apenas coordena telas, executor de armazenamento e o save ativo.

## Fluxo do save

1. A criação valida o personagem por `CharacterBuilder`.
2. `SaveGame.newGame` cria o slot principal e a posição inicial.
3. `SQLiteSaveGameRepository` serializa o estado em JSON versionado e o grava em uma transação SQLite.
4. Movimento agenda um autosave curto; o botão Salvar força a gravação imediata.
5. Ao abrir o menu, o repositório restaura o save e habilita Continuar.

O JSON possui `schemaVersion = 1`. Migrações futuras devem manter compatibilidade com saves existentes.

## Limites deste módulo

A cena 2D confirma renderização e movimento, mas não representa ainda o sistema de exploração. A progressão possui cálculo e persistência, mas distribuição de pontos e especializações pertencem ao módulo específico. O banco possui o save mínimo; tabelas de inventário, missões, NPCs e memória do mundo serão acrescentadas quando seus domínios existirem.
