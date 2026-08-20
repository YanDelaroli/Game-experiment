# Aceitação do Módulo 14 — campanha original

## Escopo fechado

Este módulo entrega **O Véu de Cinzas** sem iniciar arte, som ou polimento do Módulo 15.

- mundo original: A Fronteira do Véu;
- quatro regiões já navegáveis reaproveitadas como capítulos;
- conflito central: o Coração do Véu está falhando;
- antagonista: Magistrado Edran Voss;
- quatro atos, treze cenas e três missões encadeadas;
- Brann, Maelis e Vesper como companheiros possíveis;
- Concordato, Liga e Círculo como alianças políticas, além de rota independente;
- cinco finais persistentes;
- consequências compartilhadas com memória, NPCs e facções.

## Persistência e migração

- payload atual: `schemaVersion = 10`;
- leitura compatível: schemas 1 a 9;
- saves antigos recebem campanha vazia, sem perder o ensaio narrativo;
- `narrativeProgress` e `campaignProgress` são campos independentes;
- SQLite permanece na versão 2, sem alteração destrutiva de tabela;
- projeções passam à versão 2 e incluem escopo/domínio `CAMPAIGN`;
- índices antigos são reconstruídos a partir do payload canônico.

## Verificações automatizadas

- [x] grafo com atos 1, 2, 3 e 4;
- [x] exatamente três missões e cinco finais declarados;
- [x] rotas Concordato, Liga, Círculo, independente e rendição alcançáveis;
- [x] recrutamento e aprovação de companheiro persistentes;
- [x] aliança, missão exclusiva e consequência política persistentes;
- [x] cidade, NPC, item, traição, missão e decisão final registrados no mundo;
- [x] acontecimentos anteriores convertidos em contexto sem apagar conflitos;
- [x] campanha restaurada sem substituir o ensaio narrativo;
- [x] schema 9 migrado uma única vez para campanha vazia;
- [x] round-trip do schema 10 preserva a campanha;
- [x] diário e projeções mantêm `CAMPAIGN` separado dos demais escopos;
- [x] manifesto continua sem permissão de internet.

## Roteiro manual no aparelho

1. Instale a atualização sobre um save criado no Módulo 13.
2. Abra **Banco offline** e confirme SQLite v2, projeção v2 e payload schema 10.
3. Volte ao acampamento e inicie **O Véu de Cinzas**.
4. Escolha um companheiro e uma facção; feche o aplicativo após cada ato e confirme a retomada na mesma cena.
5. Termine uma rota e confira o final no menu, no diário, na memória do mundo, no elenco e na tela de facções.
6. Confirme que o ensaio narrativo continua com seu progresso anterior.
7. Ative modo avião antes de repetir a abertura, escolhas, salvamento e restauração.

## Fora deste módulo

- sprites e cenários 2.5D isométricos;
- retratos finais, animações, música e efeitos sonoros;
- batalhas e recompensas da campanha acionadas automaticamente;
- matriz manual completa de regressão do Módulo 16.
