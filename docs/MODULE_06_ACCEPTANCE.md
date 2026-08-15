# Aceitação — Módulo 6

## Escopo aceito

- `WorldMemory` imutável e consultável no save principal;
- estados de NPC vivo ou morto;
- cidades de pé, salvas ou destruídas;
- missões em andamento, concluídas ou fracassadas com desfecho;
- facções inimigas;
- personagens traídos;
- itens encontrados;
- decisões importantes com desfecho e resumo;
- histórico ordenado com estado anterior, estado novo, origem e descrição;
- repetição idempotente sem criar eventos duplicados;
- rejeição segura de fatos terminais contraditórios;
- tela para registrar e consultar cada categoria separadamente;
- autosave e restauração SQLite da memória completa;
- migração compatível dos schemas 1, 2 e 3 para o schema 4.

## Regras de coerência

| Fato atual | Transição aceita nesta entrega | Transição recusada |
|---|---|---|
| NPC vivo | permanecer vivo ou morrer | — |
| NPC morto | permanecer morto | voltar a vivo sem regra de ressurreição |
| Cidade salva | permanecer salva ou ser destruída depois | apagar o salvamento voltando a “de pé” |
| Cidade destruída | permanecer destruída | salvar ou restaurar sem regra de reconstrução |
| Missão ativa | concluir ou falhar | — |
| Missão resolvida | repetir exatamente o mesmo desfecho | trocar status ou desfecho |
| Facção inimiga | repetir o mesmo fato | — |
| Traição ou item encontrado | repetir o mesmo fato | apagar o acontecimento |
| Decisão importante | repetir o mesmo desfecho | atribuir outro desfecho ao mesmo ID |

Uma repetição válida retorna sucesso sem mudança e preserva o número de eventos. Uma contradição retorna recusa, não altera a fotografia do mundo e não chega ao banco.

## Persistência e compatibilidade

O payload passa para `schemaVersion = 4` e adiciona `worldMemory` com:

- mapas de NPCs, cidades, missões e decisões;
- conjuntos de facções inimigas, traições e itens;
- lista sequencial de acontecimentos.

O leitor mantém as migrações anteriores:

- schema 1: preserva personagem e posição; inicia exploração, narrativa e memória;
- schema 2: preserva personagem e exploração; inicia narrativa e memória;
- schema 3: preserva personagem, exploração e narrativa; inicia memória vazia;
- schema 4: restaura toda a fotografia e o histórico do mundo.

A tabela SQLite permanece igual: o payload JSON versionado continua sendo gravado em uma transação local.

## Verificações automatizadas

```bash
./gradlew :core:model:test :core:rules:test :core:combat:test :core:exploration:test :core:narrative:test :core:world:test :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

Os testes novos cobrem:

- imutabilidade e cópias defensivas da memória;
- sequência contínua do histórico;
- morte de NPC e bloqueio de ressurreição implícita;
- cidade salva, destruição posterior e bloqueio de restauração implícita;
- início, conclusão, falha, idempotência e desfechos conflitantes de missão;
- facção inimiga, traição e item sem duplicação;
- decisão importante com desfecho travado;
- metadados de auditoria e preservação de fotografias anteriores;
- conjunto de prova com todas as sete categorias requeridas;
- round-trip do schema 4 e migração do schema 3.

Com as suítes anteriores, são **121 testes automatizados**. A autoverificação no aplicativo registra nove fatos, consulta todas as categorias e repete o round-trip completo pelo SQLite.

## Roteiro manual em aparelho ou emulador

- [ ] Criar ou continuar uma jornada e abrir **Memória do mundo** no acampamento.
- [ ] Registrar Iara viva e Orrin morto; conferir os dois estados atuais.
- [ ] Registrar uma cidade salva e outra destruída.
- [ ] Concluir a missão e registrar facção inimiga, traição, item e decisão.
- [ ] Confirmar nove fatos e nove acontecimentos depois de usar o conjunto completo.
- [ ] Tocar novamente nos mesmos botões e confirmar que o histórico não cresce.
- [ ] Executar **Testar proteção contra contradição** e confirmar a recusa sem mudança.
- [ ] Voltar ao menu, encerrar o processo, reabrir o jogo e conferir fatos e histórico.
- [ ] Abrir saves das versões 0.3, 0.4 e 0.5 e confirmar a migração sem perda.
- [ ] Executar **Verificar os Módulos 1 a 6** no menu.
- [ ] Repetir em modo avião e confirmar que nenhuma função é perdida.

## Fora de escopo

O laboratório registra estado, mas não cria personalidades, objetivos próprios, aprovação ou comportamento autônomo de NPCs e companheiros. Reputação numérica e política pertencem ao Módulo 8; posse e uso dos itens pertencem ao Módulo 9. O cenário continua sendo conteúdo de prova, não a campanha do Módulo 14.

## Condição para iniciar o Módulo 7

O APK deve compilar, o lint e os 121 testes precisam permanecer verdes, os quatro schemas de save devem ser legíveis, repetições não podem duplicar eventos, contradições não podem corromper o estado e nenhuma permissão de rede pode aparecer no APK.
