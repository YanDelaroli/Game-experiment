# Arquitetura dos Módulos 1 a 10

## Princípios

- **Offline por construção:** o manifesto não solicita `android.permission.INTERNET`; todo estado é local.
- **Domínio independente:** `:core:model` é Java puro e pode ser testado sem Android.
- **Regras reproduzíveis:** `:core:rules` recebe uma fonte de dados por contrato, permitindo testes com resultados fixos.
- **Combate isolado:** `:core:combat` é Java puro, reutiliza a resolução de d20 e não depende de Android nem da interface.
- **Exploração isolada:** `:core:exploration` é Java puro; mapa, viagem e eventos não dependem de Android nem de conteúdo narrativo.
- **Narrativa orientada a dados:** `:core:narrative` é Java puro; histórias são grafos validados de cenas, escolhas, condições, efeitos e finais.
- **Memória auditável:** `:core:world` é Java puro; fatos atuais derivam de transições tipadas e mantêm um histórico sequencial.
- **Relações pessoais isoladas:** `:core:npc` é Java puro; personalidade, objetivos e aprovação produzem consequências determinísticas sem depender da interface.
- **Política independente:** `:core:faction` é Java puro; reputações, missões exclusivas e conflitos não alteram silenciosamente relações pessoais.
- **Posse separada do conteúdo:** `:core:inventory` é Java puro; o save guarda estado e identificadores, enquanto peso, raridade, efeito e descrição pertencem ao catálogo.
- **Progressão validada:** `:core:progression` é Java puro; distribui moedas de evolução, valida pré-requisitos e deriva bônus e habilidades sem depender da interface.
- **Dependências apontam para o núcleo:** as features conhecem apenas os contratos e componentes de que precisam.
- **Estado explícito:** os objetos de personagem e save são imutáveis; alterações produzem novas instâncias.
- **Incrementos substituíveis:** arena, mapa e ensaio narrativo são sistemas testáveis, não uma campanha disfarçada.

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
    narrativeFeature[":feature:narrative"]
    worldFeature[":feature:world"]
    npcFeature[":feature:npc"]
    factionFeature[":feature:faction"]
    inventoryFeature[":feature:inventory"]
    progressionFeature[":feature:progression"]
    ui[":core:ui"]
    data[":core:data"]
    rules[":core:rules"]
    combat[":core:combat"]
    exploration[":core:exploration"]
    narrative[":core:narrative"]
    world[":core:world"]
    npc[":core:npc"]
    faction[":core:faction"]
    inventory[":core:inventory"]
    progression[":core:progression"]
    model[":core:model"]

    app --> menu
    app --> character
    app --> game
    app --> rulesFeature
    app --> combatFeature
    app --> explorationFeature
    app --> narrativeFeature
    app --> worldFeature
    app --> npcFeature
    app --> factionFeature
    app --> inventoryFeature
    app --> progressionFeature
    app --> progression
    app --> data
    app --> rules
    menu --> ui
    character --> ui
    character --> model
    character --> progression
    game --> ui
    game --> model
    rulesFeature --> ui
    rulesFeature --> rules
    combatFeature --> combat
    combatFeature --> ui
    combatFeature --> progression
    combat --> rules
    combat --> inventory
    combat --> progression
    combat --> model
    explorationFeature --> exploration
    explorationFeature --> ui
    exploration --> rules
    exploration --> model
    narrativeFeature --> narrative
    narrativeFeature --> ui
    narrative --> rules
    narrative --> model
    worldFeature --> world
    worldFeature --> ui
    world --> model
    npcFeature --> npc
    npcFeature --> ui
    npc --> model
    factionFeature --> faction
    factionFeature --> ui
    faction --> model
    inventoryFeature --> inventory
    inventoryFeature --> ui
    inventory --> model
    progressionFeature --> progression
    progressionFeature --> ui
    progression --> model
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

1. `CombatScenarioFactory` transforma atributos, habilidades e bônus do equipamento em estatísticas de combate e cria a arena de treinamento.
2. `CombatScreen` envia movimento, habilidade ou fim de turno ao `CombatEngine`.
3. O motor valida ações, alcance, ocupação, energia e alvo antes de alterar o estado.
4. Ataques usam d20 e a mesma classificação de críticos de `RuleEngine`; o dano usa o dado da arma ou habilidade.
5. No turno inimigo, os estados são processados e a IA escolhe entre ataque adjacente, ataque à distância e aproximação.
6. `CombatCanvasView` apenas desenha o estado atual e encaminha a célula tocada para seleção.

A arena é recriada ao entrar ou reiniciar o treinamento. Seus pontos de vida, energia e inimigos não são gravados no save; somente a carga persistente fornece bônus ao novo treinamento, sem transformar a arena em combate de campanha.

## Fluxo da exploração

1. `ExplorationWorldFactory` monta o mapa estático de 12 por 8, suas quatro regiões, terrenos, locais e tabelas de eventos.
2. `ExplorationEngine` recebe o progresso salvo e valida movimento cardinal, bordas e terreno intransponível.
3. Uma viagem válida soma as horas do terreno, marca a célula visitada e descobre o local presente nela.
4. `TravelEventTable` usa d6 injetável para decidir e selecionar um evento da região de destino.
5. `ExplorationScreen` apresenta status, inspeção, descobertas e histórico; `ExplorationMapView` apenas desenha e traduz toques em células.
6. Cada mudança produz um novo `ExplorationProgress`, integrado ao autosave por `MainActivity`.

Os eventos desta etapa são sinais de viagem, sem escolhas ou consequências mecânicas. Isso mantém o mapa independente do motor narrativo conectado pela composição do aplicativo.

## Fluxo narrativo

1. `NarrativeStory` indexa e valida o grafo: cena inicial, destinos, escolhas únicas, missões e cenas terminais.
2. `NarrativeEngine` filtra escolhas por marcas anteriores e por habilidades treinadas do personagem.
3. Escolhas sociais ou investigativas criam um `ActionCheckRequest` e reutilizam o mesmo `RuleEngine` de d20.
4. Sucesso e falha podem levar a cenas diferentes, adicionar ou remover marcas e atualizar a missão com desfechos distintos.
5. `NarrativeTextVariant` muda a fala do NPC conforme decisões anteriores; cenas terminais registram um dos finais definidos.
6. `NarrativeScreen` apenas apresenta a cena, cria os botões disponíveis e devolve o novo `NarrativeProgress` para o autosave.

`NarrativeDemoFactory` fornece dois atos curtos para provar o sistema. Esse conteúdo não define o mundo nem a campanha que serão escritos no Módulo 14.

## Fluxo da memória do mundo

1. `WorldMemoryScreen` envia um acontecimento tipado ao `WorldMemoryEngine`.
2. O motor consulta o fato atual e decide se a transição altera o mundo, é uma repetição idempotente ou contradiz um fato terminal.
3. Uma alteração válida cria um novo `WorldMemoryEvent` com sequência, alvo, estado anterior, estado novo, origem e resumo.
4. `WorldMemory` devolve uma nova fotografia imutável com mapas e conjuntos consultáveis para NPCs, cidades, missões, facções, traições, itens e decisões.
5. `MainActivity` anexa essa fotografia ao `SaveGame` e agenda o mesmo autosave SQLite usado pelos demais sistemas.
6. A tela apresenta os fatos atuais e o histórico em ordem reversa sem implementar comportamento de NPC, reputação numérica ou inventário dentro desse módulo genérico.

Fatos repetidos não duplicam o histórico. NPC morto, cidade destruída, missão resolvida e decisão importante não podem ser revertidos sem uma regra futura explícita, evitando saves internamente contraditórios.

## Fluxo de NPCs e companheiros

1. `NpcDemoFactory` fornece personagens e interações de prova separados da campanha futura.
2. `NpcRelationshipEngine` reconcilia o elenco definido com o progresso salvo e cria estados iniciais ausentes sem apagar relações existentes.
3. Cada interação declara comportamentos; as preferências do NPC convertem esses sinais em aprovação positiva, negativa ou neutra.
4. A aprovação fica limitada entre -100 e +100. Companheiros ajudam a partir de +40, abandonam em -40 e traem em -70.
5. Objetivos podem ser cumpridos ou fracassar uma única vez; interações resolvidas não podem ser usadas novamente para acumular aprovação.
6. Cada alteração cria um `NpcRelationshipEvent` sequencial com aprovação e estado antes e depois.
7. `NpcScreen` apresenta elenco, personalidade, história, objetivo, decisões e histórico; `MainActivity` anexa a nova fotografia ao autosave.

NPCs não recrutáveis sempre permanecem `NPC_ONLY`. Abandono e traição são terminais nesta entrega; uma reversão futura precisará de regra narrativa explícita em vez de editar silenciosamente o save.

## Fluxo de facções e política

1. `FactionDemoFactory` define três grupos, um conflito, três decisões e três missões exclusivas de prova.
2. `FactionEngine` reconcilia definições novas com o progresso salvo, iniciando reputações em zero sem apagar fatos existentes.
3. Uma aliança altera independentemente a reputação das três facções, escala a disputa e libera somente a missão cujo requisito foi alcançado.
4. A primeira aliança de um grupo exclusivo bloqueia as decisões rivais; aceitar sua missão marca as outras como `EXCLUDED`.
5. A conclusão altera novamente as reputações, registra a missão, resolve o conflito com uma facção dominante e cria uma consequência política consultável.
6. Cada alteração produz eventos sequenciais de reputação, missão, conflito ou desfecho, preservando o estado anterior e o novo.
7. `FactionScreen` apresenta equilíbrio de poder, ideologias, objetivos, aliança, missão e histórico; `MainActivity` envia a fotografia ao autosave.

A reputação fica entre -100 e +100 e possui os níveis hostil, desconfiada, neutra, respeitada e aliada. Uma decisão ou missão já resolvida é idempotente, e um conflito encerrado não aceita silenciosamente outro vencedor.

## Fluxo do inventário e dos equipamentos

1. `InventoryDemoFactory` fornece nove itens originais de prova e limites explícitos de tipos e peso.
2. `InventoryEngine` valida pilhas e carga antes de receber ou descartar qualquer unidade, sem alterações parciais em caso de recusa.
3. Itens equipáveis ocupam mão principal, mão secundária, cabeça, corpo ou acessório; uma arma de duas mãos ocupa e libera os dois slots como uma única cópia.
4. Modificadores são somados uma vez por item equipado. Defesa e ataques são entregues ao `CombatScenarioFactory`, bônus gerais ao `RuleEngine`, e capacidade de carga também pode vir do equipamento.
5. Consumíveis restauram vida ou energia no `CharacterProfile` e só reduzem a pilha quando produzem efeito. Itens de missão recusam descarte.
6. Cada mudança cria um `InventoryEvent` sequencial. `InventoryProgress` mantém quantidades, slots, descobertas e histórico em fotografias imutáveis.
7. `InventoryScreen` permite receber o conjunto de teste, inspecionar raridade e peso, equipar, consumir e descartar; `MainActivity` integra personagem e inventário ao mesmo autosave.

O catálogo não é serializado. Assim, a campanha futura poderá associar recompensas narrativas aos mesmos identificadores sem duplicar descrições ou transformar o save em fonte de definições. Itens desconhecidos de versões futuras são preservados pelo estado salvo.

## Fluxo da progressão

1. `CharacterProfile.gainExperience` preserva a curva existente e concede moedas em marcos determinísticos: atributo em cada nível, habilidade nos pares, talento nos múltiplos de 3 e especialização nos múltiplos de 5.
2. `ProgressionEngine` valida saldo, limite de atributo, duplicidade e os requisitos de cada `SpecializationDefinition` antes de produzir um novo perfil imutável.
3. Talentos aprendidos passam a formar um conjunto que sempre contém a escolha inicial; bônus de vida, energia e experiência se acumulam sem substituir essa origem.
4. `ProgressionCatalog` mantém quatro caminhos de prova. Cada um exige nível 5, um atributo efetivo 4 e uma habilidade treinada, e entrega bônus e habilidades declarados.
5. `ProgressionBonuses` é derivado do perfil, não serializado. O aplicativo o entrega ao motor de regras e ao `CombatScenarioFactory`, evitando gravar cálculos redundantes no save.
6. A arena recebe somente as habilidades liberadas: ações básicas sempre existem; primeiros socorros exige Medicina; golpe lacerante e disparo concussivo dependem das especializações correspondentes.
7. `ProgressionScreen` permite receber XP de prova e distribuir cada moeda. Toda alteração retorna o perfil à `MainActivity`, que usa o autosave SQLite existente.

Os botões de XP são um laboratório enquanto missões e recompensas de campanha não existem. Surto rúnico e Palavra de comando já são registrados como habilidades liberadas e seus caminhos aplicam bônus passivos; suas ações próprias serão conectadas ao conteúdo que as utilizar, sem acoplar a progressão a uma campanha prematura.

## Fluxo do save

1. A criação valida o personagem por `CharacterBuilder`.
2. `SaveGame.newGame` cria o slot principal, a posição da cena, exploração, narrativa, memória, relações, política e inventário ainda vazios; a progressão nasce no próprio personagem.
3. `SQLiteSaveGameRepository` serializa o estado em JSON versionado e o grava em uma transação SQLite.
4. Movimento, viagem ou decisão agenda um autosave curto; o botão Salvar força a gravação imediata.
5. Ao abrir o menu, o repositório restaura o save e habilita Continuar.

O JSON possui `schemaVersion = 8`. O leitor continua aceitando os schemas 1 a 7: cria os estados ausentes de cada módulo e preserva todos os dados anteriores. Na primeira leitura de um personagem antigo, o codec concede os pontos de habilidade e especialização correspondentes ao nível já alcançado; ao regravar como schema 8, esses saldos passam a ser explícitos e não são duplicados. Talentos, especializações e as duas novas moedas são persistidos no personagem. O codec usa Gson tanto no Android quanto nos testes JVM; fixtures legadas verificam todas as migrações em cada execução da CI.

## Limites desta entrega

O mapa possui locais examináveis, mas não interiores navegáveis nem encontros conectados ao combate. Os eventos, itens e experiência ainda são concedidos por laboratórios, não por missões da campanha. A geração procedural de conteúdo secundário pertence ao Módulo 11. A direção 2.5D isométrica será aplicada no módulo de arte e polimento, depois da estabilização dos sistemas.
