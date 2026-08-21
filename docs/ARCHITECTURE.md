# Arquitetura dos Módulos 1 a 19

## Princípios

- **Offline por construção:** o manifesto não solicita `android.permission.INTERNET`; todo estado é local.
- **Domínio independente:** `:core:model` é Java puro e pode ser testado sem Android.
- **Regras reproduzíveis:** `:core:rules` recebe uma fonte de dados por contrato, permitindo testes com resultados fixos.
- **Combate isolado:** `:core:combat` é Java puro, reutiliza a resolução de d20 e não depende de Android nem da interface.
- **Exploração isolada:** `:core:exploration` é Java puro; mapa, viagem e eventos não dependem de Android nem de conteúdo narrativo.
- **Narrativa orientada a dados:** `:core:narrative` é Java puro; histórias são grafos validados de cenas, escolhas, condições, efeitos e finais.
- **Campanha por composição:** `:core:campaign` mantém o conteúdo original separado dos motores e coordena consequências públicas entre eles.
- **Memória auditável:** `:core:world` é Java puro; fatos atuais derivam de transições tipadas e mantêm um histórico sequencial.
- **Relações pessoais isoladas:** `:core:npc` é Java puro; personalidade, objetivos e aprovação produzem consequências determinísticas sem depender da interface.
- **Política independente:** `:core:faction` é Java puro; reputações, missões exclusivas e conflitos não alteram silenciosamente relações pessoais.
- **Posse separada do conteúdo:** `:core:inventory` é Java puro; o save guarda estado e identificadores, enquanto peso, raridade, efeito e descrição pertencem ao catálogo.
- **Progressão validada:** `:core:progression` é Java puro; distribui moedas de evolução, valida pré-requisitos e deriva bônus e habilidades sem depender da interface.
- **Procedural reproduzível:** `:core:procedural` é Java puro; a seed, a sequência, o tipo, o nível e o bioma determinam todo conteúdo secundário sem consultar relógio ou rede.
- **Persistência aditiva:** `:core:data` conserva o JSON versionado como fonte canônica e deriva índices SQLite descartáveis; migrar o banco nunca exige apagar ou reescrever saves.
- **Interface inclusiva:** `:core:ui` aplica texto escalável, alto contraste, cabeçalhos semânticos e alvos de toque mínimos sem misturar preferências visuais com a jornada.
- **Mídia isolada:** `:core:media` concentra projeção isométrica, atlas, composição de aparência, arte e áudio; regras e saves não conhecem bitmaps, reprodução ou animação.
- **Colisão verificável:** `WorldCollisionMap` pertence ao modelo Java puro; o desenho e a movimentação consultam a mesma ocupação imutável, sem inferir física a partir de pixels.
- **Animação não persistente:** `IsometricAnimation` interpola poses localmente; relógio, direção, dano visual e impactos nunca alteram o save ou os motores de combate e exploração.
- **Diário sem acoplamento:** `:core:journal` projeta missões da campanha, narrativas, mundiais e políticas em uma consulta comum, preservando identificadores e estados por escopo.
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
    campaignFeature[":feature:campaign"]
    worldFeature[":feature:world"]
    npcFeature[":feature:npc"]
    factionFeature[":feature:faction"]
    inventoryFeature[":feature:inventory"]
    progressionFeature[":feature:progression"]
    proceduralFeature[":feature:procedural"]
    storageFeature[":feature:storage"]
    journalFeature[":feature:journal"]
    settingsFeature[":feature:settings"]
    ui[":core:ui"]
    media[":core:media"]
    data[":core:data"]
    rules[":core:rules"]
    combat[":core:combat"]
    exploration[":core:exploration"]
    narrative[":core:narrative"]
    campaign[":core:campaign"]
    world[":core:world"]
    npc[":core:npc"]
    faction[":core:faction"]
    inventory[":core:inventory"]
    progression[":core:progression"]
    procedural[":core:procedural"]
    journal[":core:journal"]
    model[":core:model"]

    app --> menu
    app --> character
    app --> game
    app --> rulesFeature
    app --> combatFeature
    app --> explorationFeature
    app --> narrativeFeature
    app --> campaignFeature
    app --> worldFeature
    app --> npcFeature
    app --> factionFeature
    app --> inventoryFeature
    app --> progressionFeature
    app --> proceduralFeature
    app --> storageFeature
    app --> journalFeature
    app --> settingsFeature
    app --> media
    app --> progression
    app --> procedural
    app --> data
    app --> rules
    menu --> ui
    menu --> media
    character --> ui
    character --> model
    character --> progression
    game --> ui
    game --> model
    game --> media
    rulesFeature --> ui
    rulesFeature --> rules
    combatFeature --> combat
    combatFeature --> ui
    combatFeature --> media
    combatFeature --> progression
    combat --> rules
    combat --> inventory
    combat --> progression
    combat --> model
    explorationFeature --> exploration
    explorationFeature --> ui
    explorationFeature --> media
    exploration --> rules
    exploration --> model
    narrativeFeature --> narrative
    narrativeFeature --> ui
    campaignFeature --> campaign
    campaignFeature --> ui
    campaignFeature --> media
    campaign --> narrative
    campaign --> world
    campaign --> npc
    campaign --> faction
    campaign --> rules
    campaign --> model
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
    proceduralFeature --> procedural
    proceduralFeature --> ui
    proceduralFeature --> model
    storageFeature --> data
    storageFeature --> ui
    journalFeature --> journal
    journalFeature --> ui
    settingsFeature --> ui
    journal --> model
    procedural --> model
    rules --> model
    ui --> model
    ui --> media
    media --> model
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
6. `CombatCanvasView` projeta a grade em losangos, compõe e anima a aparência 2.5D salva do protagonista durante caminhada, ataques e danos, desenha sprites por profundidade e converte o toque à célula lógica sem alterar o motor.

A arena é recriada ao entrar ou reiniciar o treinamento. Seus pontos de vida, energia e inimigos não são gravados no save; somente a carga persistente fornece bônus ao novo treinamento, sem transformar a arena em combate de campanha.

## Fluxo da exploração

1. `ExplorationWorldFactory` monta o mapa estático de 12 por 8, suas quatro regiões, terrenos, locais e tabelas de eventos.
2. `ExplorationEngine` recebe o progresso salvo e valida movimento cardinal, bordas e terreno intransponível.
3. Uma viagem válida soma as horas do terreno, marca a célula visitada e descobre o local presente nela.
4. `TravelEventTable` usa d6 injetável para decidir e selecionar um evento da região de destino.
5. `ExplorationScreen` apresenta status, inspeção, descobertas e histórico; `ExplorationMapView` usa a projeção compartilhada, extruda o terreno, anima o protagonista durante viagens ou recusas e ordena árvores, rochas e construções pela profundidade, preservando a tradução dos toques.
6. Cada mudança produz um novo `ExplorationProgress`, integrado ao autosave por `MainActivity`.

Os eventos desta etapa são sinais de viagem, sem escolhas ou consequências mecânicas. Isso mantém o mapa independente do motor narrativo conectado pela composição do aplicativo.

## Fluxo narrativo

1. `NarrativeStory` indexa e valida o grafo: cena inicial, destinos, escolhas únicas, missões e cenas terminais.
2. `NarrativeEngine` filtra escolhas por marcas anteriores e por habilidades treinadas do personagem.
3. Escolhas sociais ou investigativas criam um `ActionCheckRequest` e reutilizam o mesmo `RuleEngine` de d20.
4. Sucesso e falha podem levar a cenas diferentes, adicionar ou remover marcas e atualizar a missão com desfechos distintos.
5. `NarrativeTextVariant` muda a fala do NPC conforme decisões anteriores; cenas terminais registram um dos finais definidos.
6. `NarrativeScreen` apenas apresenta a cena, cria os botões disponíveis e devolve o novo `NarrativeProgress` para o autosave.

`NarrativeDemoFactory` fornece dois atos curtos para provar o sistema. Esse conteúdo permanece como laboratório de regressão e não se mistura com a campanha principal do Módulo 14.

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

Os botões de XP continuam sendo um laboratório; a campanha principal ainda não concede experiência automaticamente. Surto rúnico e Palavra de comando são registrados como habilidades liberadas e seus caminhos aplicam bônus passivos sem acoplar o motor de progressão ao conteúdo.

## Fluxo da geração procedural

1. `SaveGame` guarda uma seed do mundo, a próxima sequência e no máximo 30 `ProceduralRecord` completos.
2. `ProceduralEngine` mistura a seed, a sequência e o tipo de conteúdo com constantes fixas; cada chamada recebe uma seed de conteúdo independente.
3. `ProceduralGenerator` usa um xorshift64* interno e somente tabelas locais para combinar o contexto de nível e bioma.
4. O gerador produz uma estrutura genérica validada com identificador, título, resumo e detalhes jogáveis. Existem rotas próprias para nome, inimigo, tesouro, pequeno evento, missão secundária e encontro aleatório.
5. O inimigo recebe nível, vida, defesa, ataque, dano e comportamento; a missão recebe contratante, objetivo, local, complicação, recompensa e solução alternativa.
6. `ProceduralScreen` permite escolher um dos quatro biomas, gerar um tipo ou uma amostra dos seis e consultar o histórico. Cada geração devolve o novo progresso para o autosave.
7. Ao exceder 30 registros, somente o mais antigo é descartado. `nextSequence` continua crescendo, por isso reabrir o jogo ou cortar o histórico não repete conteúdo já consumido.

O mesmo `worldSeed`, sequência, tipo, nível e bioma sempre produz o mesmo resultado. Mudar qualquer uma dessas entradas cria outra combinação sem depender de `java.util.Random`, data, internet ou estado global. Os textos são conteúdo secundário original e só viram fatos canônicos quando uma regra explícita os conectar à campanha.

## Fluxo da interface e do diário

1. `MainActivity` continua sendo o único roteador e passa a expor diário e preferências tanto no menu quanto no acampamento.
2. `QuestJournalAssembler` lê uma fotografia imutável do `SaveGame` e converte missões da campanha, narrativas, fatos mundiais e tarefas políticas em entradas com escopo explícito.
3. Identificadores iguais em escopos diferentes permanecem entradas distintas; o diário não grava, conclui nem corrige missões.
4. `QuestJournalScreen` ordena as entradas por utilidade e permite filtrar todas, ativas, resolvidas ou bloqueadas.
5. `UiPreferences` grava escala de texto, alto contraste, áudio e movimento reduzido em `SharedPreferences`; a alteração recria a tela atual com a paleta compartilhada.
6. `UiKit` centraliza cores dinâmicas, tamanhos, cabeçalhos e o alvo mínimo de 48 dp. Mapas e arenas fornecem resumos textuais e mantêm botões como alternativa ao toque direto.
7. A autoverificação monta um diário a partir de um save rico e valida as fotografias imutáveis das preferências sem alterar o slot principal.

As preferências de interface e mídia não representam uma decisão do personagem. Por isso, não pertencem ao payload, não incrementam seu schema e não exigem migração do SQLite. Chaves ausentes recebem padrões seguros, e a jornada continua restaurável com o mesmo codec e as projeções v2 do banco v2.

## Fluxo da campanha original

1. `SaveGame.campaignProgress` mantém a campanha principal separada de `narrativeProgress`, que continua sendo o ensaio do motor.
2. `OriginalCampaignFactory` declara o mundo, quatro regiões, treze cenas, três missões, três rotas políticas e cinco finais de **O Véu de Cinzas**.
3. `CampaignEngine` executa escolhas no motor narrativo e aplica a consequência aceita aos motores de mundo, NPC e facção exatamente uma vez.
4. Ao iniciar, fatos anteriores relevantes são convertidos em marcas `legacy-*`; cenas reagem a Iara, à Vila do Marco, a companheiros e a reputações sem ressuscitar NPCs ou apagar cidades destruídas.
5. A campanha não oferece reinício isolado, pois decisões políticas e relações compartilhadas não poderiam ser revertidas com segurança sem reescrever o mundo.
6. `CampaignScreen` apresenta contexto, ato, diálogo, escolhas, missões, companhia, reputações e final, devolvendo sempre o `SaveGame` completo ao autosave.

## Fluxo da apresentação 2.5D e do áudio

1. `IsometricProjection.fit` calcula uma câmera 2:1 que cabe na área disponível sem conhecer Android ou qualquer domínio.
2. Acampamento, exploração e combate consultam os centros projetados e desenham losangos em ordem de profundidade; mapas interativos usam a transformação inversa para selecionar células.
3. `FantasyArt` carrega dez WebP originais por um catálogo pequeno e mantém cache; cada cena conserva desenho geométrico como fallback.
4. `FantasyAudio` pré-carrega seis efeitos em `SoundPool` e mantém uma faixa ambiente em `MediaPlayer`; exceções são absorvidas porque texto e regras continuam canônicos.
5. `MainActivity` sincroniza a reprodução com primeiro plano, pausa e preferências, liberando recursos no encerramento.
6. Seleção, fogo e impacto usam o relógio apenas para interpolação visual; movimento reduzido substitui essas animações por estados estáticos.
7. `verify-media-assets.py` valida cabeçalhos, PCM, duração e orçamento antes do APK; a autoverificação confirma que o pacote empacotado pode ser aberto.

O Módulo 15 não modifica `SaveGame`, o codec JSON, o SQLite ou os motores. A apresentação pode ser substituída ou expandida sem migrar a campanha.

## Fluxo de animação e colisão 2.5D

1. `IsometricCampLayout` declara uma única grade de 12 por 8 com 24 árvores, fogueira, pilares, paredes, ruínas e rochas tipados.
2. `WorldCollisionMap` indexa essas ocupações, recusa sobreposições, aceita somente passos cardinais e devolve resultados imutáveis mantendo a posição original quando há bloqueio.
3. `WorldCanvasView` desenha exatamente os objetos indexados e consulta o mesmo mapa antes de mover o personagem; o texto e o autosave recebem somente a posição efetivamente aceita.
4. Um save histórico que caiu sobre um objeto novo passa por `nearestWalkable`, uma busca determinística da célula livre mais próxima, sem alteração do schema ou do banco.
5. `IsometricAnimation` calcula poses de repouso, caminhada, ataque, dano ou impacto, com orientação em quatro direções e interpolação limitada por tempo.
6. `IsometricCharacterRenderer` aplica deslocamento, espelhamento, escala, rotação e cor temporários sobre a mesma aparência configurável já usada na criação, na ficha, no acampamento, no mapa e no combate.
7. A preferência de movimento reduzido elimina todas as transformações e interpolações, mantendo navegação, colisão, feedback textual e resultado mecânico intactos.

No mapa regional, árvores representam um bioma navegável, não o tronco físico de uma única célula: portanto, apenas os terrenos intransponíveis já definidos impedem viagens. Isso preserva o acesso a cidades, ruínas, missões e demais pontos de interesse.

## Fluxo dos materiais, da vegetação e do cabelo

1. `IsometricSpriteAtlas.terrain` particiona um atlas opaco 3 × 2 nos seis materiais canônicos: estrada, gramado, floresta, colinas, pântano e água.
2. `IsometricTerrainVisuals` determina espessura, altura da superfície e variação reproduzível para cada célula; colinas ficam elevadas e a água é rebaixada.
3. `ExplorationMapView` e `WorldCanvasView` recortam os materiais dentro dos losangos projetados e desenham duas faces laterais iluminadas de forma diferente, produzindo volume real no mapa e no acampamento.
4. A névoa de descoberta escurece apenas o chão. Árvores, ruínas e rochas restauram a cor e a opacidade máximas após desenhar a sombra, impedindo que o alfa semitransparente contamine o bitmap.
5. `IsometricCharacterAnchors` calibra posição horizontal, altura e escala do couro cabeludo de cada corpo; uma correção adicional acompanha as quatro linhas de pele do atlas.
6. `IsometricCharacterRenderer` usa essa âncora para compor penteados curtos, longos ou trançados em todas as telas, sem modificar a aparência persistida.
7. A fogueira usa um sprite transparente com pedras, lenha, brasas e chamas; um brilho radial local anima somente a apresentação e respeita movimento reduzido.
8. O verificador distingue atlas opacos VP8 de sprites transparentes VP8X, valida as grades, o canal alfa, as dimensões e o teto de 900.000 bytes para toda a mídia.

## Fluxo da regressão final

1. `CampaignRegressionAudit` recebe uma fotografia isolada do save, percorre todas as escolhas disponíveis em profundidade e executa cada teste com falha crítica e sucesso crítico.
2. Cada transição verifica fatos irreversíveis, ausência de conflitos preservados artificialmente e consistência entre campanha, missões, facções e memória mundial; cenas terminais precisam corresponder a um dos cinco finais públicos.
3. Marcas legadas removem escolhas contraditórias antes de apresentá-las: Iara morta não retorna, companheiros mortos não são recrutados e Vila do Marco destruída não pode receber uma tentativa de resgate.
4. `SaveCompatibilityAudit` deriva os schemas históricos 1 a 10 do mesmo save, restaura os domínios disponíveis em cada época, verifica pontos retroativos, reabre o payload canônico e reconstrói as projeções sem modificar o slot real.
5. `FinalJourneyRegressionTest` compõe campanha, inventário, especialização, combate, exploração, diário, projeções e 120 gerações procedurais para capturar falhas que testes isolados não revelam.
6. `verify-test-reports.py` inspeciona os XMLs JUnit e rejeita tarefas ausentes, suítes finais não executadas, falhas, erros, testes ignorados ou redução abaixo do piso mínimo da matriz.
7. Após lint, build e inspeção do manifesto, a CI instala o APK idêntico em Android API 26 e 35. `smoke-android-emulator.py` ativa modo avião, executa a autoverificação interna, cria um personagem, confirma o bloqueio por um pilar, move o avatar por um espaço livre, encerra o processo e confirma restauração de posição e campanha.

Os auditores não introduzem schema, armazenamento, internet ou sistemas adicionais. A verificação de aparelho real não é confundida com execução em emulador: GPUs, fabricantes e versões físicas específicas são cobertas pelo roteiro manual da matriz final.

## Fluxo do save

1. A criação valida o personagem por `CharacterBuilder`.
2. `SaveGame.newGame` cria o slot principal, a posição da cena, exploração, campanha, narrativa de teste, memória, relações, política e inventário ainda vazios, além da seed procedural derivada da jornada; a progressão nasce no próprio personagem.
3. `SQLiteSaveGameRepository` serializa o estado em JSON versionado, deriva as projeções e grava ambos na mesma transação SQLite.
4. Movimento, viagem ou decisão agenda um autosave curto; o botão Salvar força a gravação imediata.
5. Ao abrir o menu, o repositório restaura o save e habilita Continuar.

O JSON possui `schemaVersion = 10`. O leitor continua aceitando os schemas 1 a 9: cria os estados ausentes de cada módulo e preserva todos os dados anteriores. Na primeira leitura de um personagem anterior ao schema 8, o codec concede os pontos de habilidade e especialização correspondentes ao nível já alcançado; ao regravar, esses saldos passam a ser explícitos e não são duplicados. Para schemas anteriores ao 9, a migração deriva uma seed procedural estável do slot, personagem e data original, inicia a sequência em 1 e não inventa histórico. Todo schema 1 a 9 recebe `campaignProgress` vazio; após gravar como schema 10, atos, decisões, missões e final ficam explícitos. O codec usa Gson tanto no Android quanto nos testes JVM; fixtures legadas verificam as migrações em cada execução da CI.

O arquivo SQLite passa da versão 1 para a versão 2 por uma migração exclusivamente aditiva. `game_saves` permanece intacta e continua sendo a única fonte necessária para restaurar uma jornada. As novas tabelas indexam personagem, itens, slots equipados, fatos do mundo, NPCs, missões, facções e eventos/decisões. `save_projection_index` associa a projeção ao `updated_at` do payload e à versão do projetor. Se um índice estiver ausente ou antigo, o repositório decodifica o payload e o reconstrói; uma falha em um slot corrompido não bloqueia os demais.

Salvar usa uma única transação: substitui o payload, limpa as linhas derivadas, insere a nova fotografia e só então marca a projeção como atual. Chaves estrangeiras com `ON DELETE CASCADE` removem todas as linhas do slot ao apagar uma jornada. `StorageScreen` executa uma inspeção somente leitura, compara as contagens reais às esperadas e permite validar a migração no próprio aparelho.

## Limites desta entrega

O mapa possui locais examináveis, mas não interiores navegáveis nem encontros procedurais conectados automaticamente ao combate. Conteúdo gerado não altera inventário, missões ou memória do mundo sem uma regra explícita. A campanha usa escolhas narrativas para suas travessias; batalhas roteirizadas e recompensas físicas não são disparadas automaticamente. O diário é uma projeção de consulta, não um novo motor de missões. A direção 2.5D já está aplicada e a matriz final verifica os contratos disponíveis; testes em fabricantes ou GPUs físicas continuam dependendo de dispositivos reais.
