# Aceitação — Módulo 7

## Escopo aceito

- definições de NPC com nome, papel, título, personalidade, história e preferências;
- objetivos próprios com estado ativo, cumprido ou fracassado;
- três companheiros recrutáveis e um NPC não recrutável no conteúdo de prova;
- aprovação independente por personagem, limitada entre -100 e +100;
- níveis de relação hostil, desconfiado, neutro, confiável e devotado;
- reações determinísticas aos comportamentos declarados por uma escolha;
- estados disponível, ativo, ajudando, abandonou e traiu para companheiros;
- interações únicas e protegidas contra repetição para impedir ganho artificial de aprovação;
- histórico sequencial com aprovação e estado antes e depois;
- tela de elenco, perfil, objetivo, escolhas, reação e histórico;
- autosave e restauração SQLite das relações completas;
- migração compatível dos schemas 1, 2, 3 e 4 para o schema 5.

## Regras de relação

| Regra | Resultado |
|---|---|
| comportamento aprovado | +15 de aprovação por marcador |
| comportamento desaprovado | -15 de aprovação por marcador |
| aprovação a partir de +40 | companheiro passa a ajudar ativamente |
| aprovação até -40 | companheiro abandona o grupo |
| aprovação até -70 | companheiro trai o jogador |
| nova aprovação calculada | limitada ao intervalo de -100 a +100 |
| interação já resolvida | aceita sem mudança e sem novo evento |
| objetivo com desfecho conflitante | recusado sem alterar o progresso |
| abandono ou traição | terminal nesta entrega |
| NPC não recrutável | permanece `NPC_ONLY`, mas reage às escolhas |

A traição tem precedência sobre o abandono quando uma única decisão cruza os dois limiares. Recrutamento, ajuda, abandono e traição geram eventos tipados; interações comuns também preservam sua justificativa no histórico.

## Conteúdo de prova

| Personagem | Papel | Objetivo demonstrado | Consequência demonstrável |
|---|---|---|---|
| Brann Varo | companheiro | proteger refugiados | ajuda após decisões honradas e compassivas |
| Maelis Venn | companheira | preservar o atlas livre | abandona se o atlas for destruído |
| Vesper Tal | companheira | recuperar o livro de dívidas | trai após ser entregue aos caçadores |
| Iara | NPC | proteger a ponte | aprova provas e desaprova suborno sem entrar no grupo |

Esses personagens existem para provar os contratos. Eles não definem o mundo, o elenco ou a história da campanha do Módulo 14.

## Persistência e compatibilidade

O payload passa para `schemaVersion = 5` e adiciona `npcRoster` com:

- aprovação, estado e objetivos de cada NPC;
- identificadores das interações já resolvidas;
- histórico sequencial das relações.

O leitor mantém as migrações anteriores:

- schema 1: preserva personagem e posição; inicia os sistemas posteriores vazios;
- schema 2: também preserva exploração;
- schema 3: também preserva narrativa;
- schema 4: também preserva memória do mundo e inicia o elenco vazio;
- schema 5: restaura toda a fotografia e o histórico das relações.

Ao abrir a tela, o motor reconcilia definições novas com um save já existente: acrescenta NPCs e objetivos ausentes, preservando aprovação, estados, decisões e histórico anteriores.

## Verificações automatizadas

```bash
./gradlew :core:model:test :core:rules:test :core:combat:test :core:exploration:test :core:narrative:test :core:world:test :core:npc:test :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

Os 22 testes de `:core:npc` cobrem:

- validação de definições, objetivos, preferências e IDs duplicados;
- inicialização e reconciliação do elenco;
- recrutamento permitido, repetido e recusado;
- cálculo da aprovação e limites do intervalo;
- ajuda, abandono e traição nos limiares definidos;
- reação de NPC não recrutável;
- idempotência de interações e proteção de estados terminais;
- objetivos cumpridos, fracassados e contraditórios;
- fotografias anteriores imutáveis e histórico sequencial;
- todos os desfechos do conjunto de prova.

Dez testes novos de `:core:model` cobrem estado, níveis de relação, contagens, cópias defensivas, eventos e preservação no save. Um teste novo de `:core:data` cobre migração do schema 4; os sete testes do codec validam todas as versões, round-trip atual e rejeição segura de conteúdo incompatível. Com as suítes anteriores, são **154 testes automatizados**.

A autoverificação no aplicativo recruta três companheiros, produz ajuda, abandono e traição, resolve um objetivo, registra a reação de Iara e faz o round-trip completo pelo SQLite.

## Roteiro manual em aparelho ou emulador

- [ ] Criar ou continuar uma jornada e abrir **NPCs e companheiros** no acampamento.
- [ ] Conferir quatro perfis com história, personalidade, preferências e objetivo próprio.
- [ ] Recrutar Brann, escolher proteger os refugiados e confirmar estado **Ajudando**.
- [ ] Recrutar Maelis, destruir o atlas e confirmar estado **Abandonou**.
- [ ] Recrutar Vesper, entregá-la aos caçadores e confirmar estado **Traiu**.
- [ ] Apresentar provas a Iara e confirmar que a aprovação muda sem permitir recrutamento.
- [ ] Tentar repetir escolhas resolvidas e confirmar que aprovação e histórico não aumentam.
- [ ] Voltar ao menu, encerrar o processo, reabrir e conferir elenco, objetivos e sete eventos.
- [ ] Abrir saves das versões 0.3, 0.4, 0.5 e 0.6 e confirmar migração sem perda.
- [ ] Executar **Verificar os Módulos 1 a 7** no menu.
- [ ] Repetir em modo avião e confirmar que nenhuma função é perdida.

## Fora de escopo

As relações pessoais ainda não calculam reputação política nem conflitos entre grupos; isso pertence ao Módulo 8. Companheiros não entram na arena, carregam inventário ou usam equipamento nesta etapa. A aparência 2.5D isométrica, retratos e animações serão criados no Módulo 15, depois de estabilizar os sistemas principais.

## Condição para iniciar o Módulo 8

O APK deve compilar, o lint e os 154 testes precisam permanecer verdes, os cinco schemas de save devem ser legíveis, interações repetidas ou contraditórias não podem corromper as relações e nenhuma permissão de rede pode aparecer no APK.
