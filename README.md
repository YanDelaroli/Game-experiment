# RPG Solo Offline

Base nativa para um RPG 2.5D isométrico de um jogador no Android, concebido para funcionar sem internet e evoluir em módulos pequenos e testáveis.

> Estado atual: **Módulos 1 a 19 concluídos**. A campanha original está jogável com personagem 2.5D personalizável e animado, cabelos ajustados a cada corpo, colisões físicas, terrenos isométricos texturizados em relevo, árvores opacas, fogueira detalhada, arte e áudio offline e validação do APK em duas versões Android sem conectividade.

## O que já funciona

- menu principal com nova jornada, continuação, exclusão do save e autoverificação;
- criação de personagem com nome e modelo isométrico 2.5D configurável sobre pedestal;
- 12 combinações reais de corpo e pele, com quatro penteados e cinco cores compostos dinamicamente;
- cabelo posicionado e dimensionado sobre o crânio real de cada corpo e tom de pele, sem deslocamento nos modelos leve, equilibrado ou robusto;
- mesma aparência renderizada na criação, na ficha, no acampamento, no mapa e no combate;
- animações 2.5D de repouso, caminhada em quatro direções, ataque, dano e impacto contra obstáculos;
- interpolação de movimento e orientação isométrica respeitando a preferência de movimento reduzido;
- 24 objetos sólidos no acampamento: árvores, fogueira, pilares, paredes, ruínas e rochas;
- movimentação e renderização consultando o mesmo mapa físico, sem atravessar objetos nem alterar a posição em uma colisão;
- reposicionamento seguro de saves antigos que ficaram sobre obstáculos adicionados nesta entrega;
- 6 origens, 6 atributos, 12 habilidades, 4 talentos e 4 defeitos originais;
- vida, energia, experiência, níveis e quatro tipos de pontos de progressão;
- testes de ação com d20, seis dificuldades e quatro resultados possíveis;
- modificadores transparentes de atributo, treinamento, equipamento e condições acumuláveis;
- rolador livre de d4, d6, d8, d10, d12 e d20;
- arena 2.5D isométrica por turnos com duas ações por rodada e seleção de alvo por toque;
- movimento em grade, ataques corpo a corpo e à distância e cinco habilidades;
- sangramento, veneno e atordoamento, com duração e efeitos por turno;
- dois inimigos com IA para atacar, disparar ou avançar conforme a distância;
- vitória, derrota, reinício da arena e registro legível das ações;
- mapa isométrico de 12 por 8 células com quatro regiões e seis tipos de terreno;
- estrada, gramado, floresta, colinas, pântano e água com texturas exclusivas, alturas próprias e faces laterais extrudadas em 2.5D;
- acampamento com chão isométrico texturizado, caminhos de pedra e uma fogueira original com lenha, pedras, brasas e chamas;
- árvores e rochas totalmente opacas tanto no acampamento quanto nas regiões ainda não visitadas;
- cidades, masmorras, ruínas e pontos de interesse representados por miniaturas arquitetônicas próprias;
- carvalhos, pinheiros, salgueiros e rochas isométricos, com ordenação por profundidade e terreno em relevo;
- terreno intransponível, tempo de viagem e eventos aleatórios específicos de cada região;
- inspeção por toque, histórico de viagem e progresso da exploração persistido no save;
- motor narrativo genérico com atos, cenas, condições e consequências;
- diálogos ramificados com opções de persuasão, intimidação, enganação e investigação;
- opções especiais liberadas por habilidades treinadas e testes integrados ao d20;
- missão demonstrativa com soluções por prova, acordo, intimidação ou mentira;
- quatro finais demonstráveis, reações condicionais de NPC e histórico de decisões;
- progresso narrativo persistido localmente com migração dos saves anteriores;
- campanha original **O Véu de Cinzas**, separada do ensaio narrativo e dividida em quatro atos;
- mundo da Fronteira do Véu, quatro regiões, conflito central e antagonista com objetivo próprio;
- treze cenas, três missões encadeadas e soluções físicas, investigativas, sociais e furtivas;
- Brann, Maelis ou Vesper como companhia de campanha, além de rota independente;
- alianças com Concordato, Liga ou Círculo integradas às reputações e missões políticas;
- cinco finais alcançáveis, incluindo vitória de Voss, com destinos permanentes para cidade, NPCs e mundo;
- acontecimentos dos módulos anteriores reconhecidos no início da campanha sem apagar fatos incompatíveis;
- memória consultável de NPCs vivos ou mortos, cidades salvas ou destruídas e missões resolvidas;
- registro de facções inimigas, personagens traídos, itens encontrados e decisões importantes;
- histórico ordenado e imutável dos acontecimentos, com repetição idempotente e conflitos recusados;
- tela própria para registrar, consultar e testar cada categoria da memória persistente;
- quatro personagens de prova com personalidade, história, preferências e objetivos próprios;
- três companheiros recrutáveis e um NPC não recrutável;
- aprovação entre -100 e +100, cinco níveis de relação e reações por comportamento;
- ajuda, permanência, abandono e traição determinados por limiares explícitos;
- histórico imutável das relações e interações únicas protegidas contra repetição;
- tela de elenco com perfil, objetivos, decisões disponíveis e consequências;
- três facções originais com ideologias, objetivos e reputações independentes;
- cinco níveis de reputação, de hostil a aliada, limitados entre -100 e +100;
- conflito político persistente com tensão, confronto aberto, trégua e resolução;
- três missões de facção mutuamente exclusivas, liberadas por reputação;
- três governos finais de prova com vencedor e consequência política persistente;
- histórico auditável de reputações, missões, conflitos e desfechos;
- tela própria para comparar facções, escolher aliança e concluir a disputa;
- catálogo original com armas, armaduras, consumíveis, item de missão e artefato;
- pilhas, limite de tipos, peso total e capacidade ampliável por equipamento;
- cinco slots de equipamento e resolução automática de conflitos com armas de duas mãos;
- bônus equipados aplicados à defesa, aos ataques da arena e aos testes de ação;
- consumíveis que restauram vida ou energia sem serem gastos quando os recursos estão cheios;
- itens de missão protegidos contra descarte e equipamentos raros com modificadores acumuláveis;
- histórico auditável de recebimento, descarte, consumo, equipamento e desequipamento;
- tela própria para inspecionar o catálogo, montar a carga e usar itens;
- 1 ponto de atributo por nível, 1 ponto de habilidade em níveis pares e 1 ponto de talento a cada 3 níveis;
- pontos de especialização nos níveis 5, 10, 15 e 20, com migração retroativa para personagens antigos;
- distribuição persistente de atributos até 10, novos treinamentos e múltiplos talentos acumuláveis;
- quatro especializações de fantasia com requisitos explícitos de nível, atributo efetivo e habilidade treinada;
- bônus de especialização aplicados à vida, energia, defesa, ataques e testes de ação;
- habilidades avançadas liberadas por Medicina ou especialização e bloqueadas na arena antes do aprendizado;
- tela própria para receber XP de prova, distribuir pontos, comparar caminhos e inspecionar habilidades;
- gerador offline de nomes, inimigos, tesouros, pequenos eventos, missões secundárias e encontros aleatórios;
- seed própria por jornada, derivação determinística por sequência e reprodução exata para o mesmo contexto;
- quatro biomas de prova e escala de ameaças, recompensas e dificuldades pelo nível atual do personagem;
- inimigos com estatísticas e comportamento, missões com complicação e solução alternativa e encontros com terreno;
- histórico procedural persistente limitado aos 30 registros mais recentes sem reiniciar o contador global;
- oficina própria para escolher o bioma, gerar cada categoria ou criar uma amostra completa;
- save `schemaVersion = 10`, compatível com os schemas 1 a 9;
- banco SQLite v2 com o payload schema 10 preservado como fonte canônica;
- projeções relacionais de personagem, inventário, equipamento, mundo, NPCs, missões, facções e histórico;
- migração aditiva v1 → v2, reconstrução automática dos índices e gravação atômica em uma transação;
- inspetor no próprio jogo para conferir versão, integridade e contagem de registros por domínio;
- acampamento reorganizado em Jornada, Mundo e relações, Personagem e Sistema;
- diário unificado de missões da campanha, narrativas, mundiais e políticas, preservando escopos independentes;
- filtros para missões ativas, resolvidas e bloqueadas, com contagens e desfechos legíveis;
- preferências offline de texto padrão, grande ou muito grande, alto contraste, áudio e movimento reduzido;
- títulos identificados como cabeçalhos, alvos de toque de pelo menos 48 dp e controles direcionais descritos;
- mapas, avatar e arena com resumos textuais atualizados para leitores de tela;
- preferências visuais e sonoras independentes do slot, sem alterar o payload schema 10 nem o SQLite v2;
- projeção isométrica 2:1 compartilhada e testada para desenho e seleção por toque;
- sprites 2.5D originais do aventureiro, saqueador e Rastejante do Brejo, com fallback geométrico;
- cenário do Farol de Âmbar e retratos de Brann, Maelis e Vesper integrados ao menu e à campanha;
- acampamento, mapa e arena com profundidade, sombras, névoa e animações sutis desativáveis;
- trilha ambiente procedural em Ogg Vorbis e seis efeitos PCM originais, reproduzidos totalmente offline;
- pacote de dez imagens e sete áudios validado automaticamente e limitado a aproximadamente 846 KB;
- cena isométrica em `Canvas` com movimento por grade;
- ficha do personagem;
- navegação entre telas e tratamento do botão Voltar;
- save local em SQLite, autosave da posição e restauração após reiniciar o app;
- auditoria exaustiva de todas as escolhas disponíveis, sucessos e falhas críticas, três missões e cinco finais;
- recusa de opções que ressuscitariam NPCs, recrutariam companheiros mortos ou tentariam salvar cidades já destruídas;
- matriz de compatibilidade dos dez schemas históricos, com reabertura idempotente e reconstrução das projeções;
- regressão integrada de campanha, combate, progressão, exploração, histórico procedural e diário;
- conferência obrigatória dos relatórios JUnit de 17 módulos e de nove suítes críticas;
- instalação real do APK e jornada automatizada em emuladores Android API 26 e 35 em modo avião;
- manifesto sem a permissão `INTERNET`.

Há um único jogador real e um único slot de save nesta etapa.

## Estrutura

| Módulo | Responsabilidade |
|---|---|
| `:app` | composição, navegação e ciclo de vida |
| `:core:model` | regras de domínio, mapa físico de colisões e modelos imutáveis |
| `:core:rules` | dados virtuais e resolução determinística de ações |
| `:core:combat` | turnos, arena, ataques, dano, estados e IA básica |
| `:core:exploration` | mapa, regiões, terrenos, locais, viagem e eventos regionais |
| `:core:narrative` | atos, cenas, condições, escolhas, missões, consequências e finais |
| `:core:world` | transições, consultas, idempotência e coerência da memória do mundo |
| `:core:npc` | personalidades, objetivos, aprovação e estados de companheiros |
| `:core:faction` | reputações, conflitos, missões exclusivas e consequências políticas |
| `:core:inventory` | catálogo, pilhas, carga, equipamentos, consumíveis e modificadores |
| `:core:progression` | distribuição de pontos, especializações, bônus e habilidades liberadas |
| `:core:procedural` | seed, gerador determinístico, contexto, conteúdo secundário e sequência |
| `:core:journal` | agregação, ordenação e filtros de missões entre domínios independentes |
| `:core:campaign` | conteúdo original, quatro atos e orquestração de narrativa, mundo, NPCs e facções |
| `:core:data` | codec versionado, schema SQLite, migração, projeções e inspeção de integridade |
| `:core:ui` | componentes visuais, preferências de acessibilidade e prévia do avatar 2.5D |
| `:core:media` | projeção, animação, âncoras corporais, materiais texturizados, layout físico, atlas isométricos, música e efeitos offline |
| `:feature:menu` | menu principal |
| `:feature:character` | criação e ficha do personagem |
| `:feature:game` | acampamento isométrico navegável |
| `:feature:rules` | laboratório interativo do sistema de regras |
| `:feature:combat` | arena isométrica e controles do combate por turnos |
| `:feature:exploration` | mapa isométrico, inspeção, viagem e registro de descobertas |
| `:feature:narrative` | diálogos ramificados, testes sociais, missão e finais de prova |
| `:feature:world` | laboratório, inspeção de fatos e histórico do mundo |
| `:feature:npc` | elenco, perfis, decisões e histórico das relações |
| `:feature:faction` | equilíbrio de poder, alianças, missões e histórico político |
| `:feature:inventory` | catálogo, carga, slots, uso de itens e histórico do inventário |
| `:feature:progression` | experiência de prova, distribuição, requisitos e resumo de habilidades |
| `:feature:procedural` | seleção de bioma, geração, resultado detalhado e histórico persistente |
| `:feature:storage` | inspeção somente leitura do banco offline e de seus índices |
| `:feature:journal` | diário consolidado, filtros, estados e desfechos de missões |
| `:feature:settings` | texto, contraste, áudio, movimento reduzido e prévia local |
| `:feature:campaign` | campanha principal, escolhas, missões, consequências e finais |

Mais detalhes estão em [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). O escopo completo e a ordem dos próximos incrementos estão em [docs/ROADMAP.md](docs/ROADMAP.md).

## Compilar e testar

Requisitos:

- JDK 17;
- Android SDK Platform 36;
- Android Studio compatível ou Gradle pela linha de comando.

Execute:

```bash
./gradlew :core:model:test :core:rules:test :core:inventory:test :core:progression:test :core:procedural:test :core:journal:test :core:combat:test :core:exploration:test :core:narrative:test :core:world:test :core:npc:test :core:faction:test :core:campaign:test :core:data:testDebugUnitTest :core:ui:testDebugUnitTest :core:media:testDebugUnitTest :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

O APK de desenvolvimento será criado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Para instalar em um aparelho ou emulador conectado:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Depois do build, a ausência da permissão de rede também pode ser conferida com:

```bash
./scripts/verify-offline-apk.sh
```

O orçamento, os formatos e as durações do pacote de mídia podem ser conferidos sem Android:

```bash
python3 ./scripts/verify-media-assets.py
```

A cobertura real da execução e uma jornada offline em um dispositivo conectado podem ser conferidas com:

```bash
python3 ./scripts/verify-test-reports.py
python3 ./scripts/smoke-android-emulator.py \
  --apk app/build/outputs/apk/debug/app-debug.apk \
  --api-level 35
```

O próprio jogo oferece **Verificar os Módulos 1 a 19** no menu para testar personagem, cabelos adaptativos, animações 2.5D, colisões físicas, árvores opacas, terreno texturizado, fogueira detalhada, construções, progressão, regras, combate, exploração, cinco finais, dez schemas de save, decisões irreversíveis, arte, áudio, memória do mundo, NPCs, facções, inventário, geração procedural, diário, acessibilidade, SQLite v2 e configuração offline no aparelho.

## Critérios desta entrega

Os critérios automatizados e roteiros manuais estão nos arquivos `docs/MODULE_01_ACCEPTANCE.md` a [docs/MODULE_19_ACCEPTANCE.md](docs/MODULE_19_ACCEPTANCE.md). A [matriz final de regressão](docs/FINAL_REGRESSION_MATRIX.md) separa o que a CI comprova automaticamente das conferências que ainda dependem de aparelhos físicos reais. A origem e o orçamento dos recursos mais recentes constam em [docs/MODULE_19_ASSETS.md](docs/MODULE_19_ASSETS.md).
