# Aceitação do Módulo 9 — inventário e equipamentos

## Escopo concluído

Este incremento adiciona um inventário offline utilizável sem antecipar a campanha. As definições dos itens ficam em `:core:inventory`; `InventoryProgress` persiste apenas identificadores, quantidades, slots, descobertas e histórico.

O catálogo de prova contém nove itens originais:

| Categoria | Itens demonstráveis |
|---|---|
| Armas | espada longa de ferro e arco longo de freixo de duas mãos |
| Armaduras | Escudo da Lanterna, cota rara dos guardiões e mochila do peregrino |
| Consumíveis | tônico de cicatrização e essência de foco |
| Missão | Carta selada da fronteira, protegida contra descarte |
| Artefato | Bússola épica da brasa imóvel |

## Regras verificáveis

- uma pilha nunca ultrapassa o máximo declarado pelo item;
- o recebimento é recusado integralmente quando excede o limite de tipos ou de peso;
- itens equipados precisam existir no inventário e ocupar seu slot compatível;
- o arco de duas mãos ocupa mão principal e secundária usando uma única cópia;
- equipar o arco desequipa espada e escudo na mesma operação auditável;
- equipar um item em um slot ocupado substitui o anterior;
- modificadores de um item de duas mãos são somados uma única vez;
- espada, escudo e armadura alteram de fato os atributos do jogador na arena, e o artefato modifica testes de ação;
- a mochila aumenta a capacidade e não pode ser retirada enquanto seu bônus for necessário;
- consumíveis só reduzem a pilha quando restauram vida ou energia;
- a última unidade de um item equipado não pode ser descartada;
- itens de missão não podem ser descartados;
- itens desconhecidos de uma versão futura permanecem no save;
- toda mudança válida produz um evento com sequência contínua e a operação recusada não altera o estado.

## Persistência e migração

O payload passa para `schemaVersion = 7` e adiciona `inventory` com:

- `quantities`;
- `equipment` por slot;
- `discoveredItems`;
- `history` de recebimentos, remoções, consumo e trocas de equipamento.

O leitor continua aceitando os schemas 1 a 6. Um save do Módulo 8 preserva personagem, exploração, narrativa, memória, NPCs, facções e política, inicializando apenas o inventário como vazio. O round-trip do schema 7 cobre quantidades, slots e eventos.

## Validação automatizada

A suíte possui 245 testes JUnit distribuídos pelos módulos. Os testes novos cobrem:

- invariantes e cópias defensivas de `InventoryProgress` e `InventoryEvent`;
- validação das cinco categorias, raridades, consumíveis, modificadores e slots;
- pilhas, peso, limite de tipos e operações atômicas;
- equipamento, substituição, duas mãos e capacidade concedida por item;
- consumo, proteção de item de missão e descarte seguro;
- preservação de itens desconhecidos e reconciliação de arma de duas mãos;
- aplicação dos bônus na arena;
- migração do schema 6 para o 7 e round-trip SQLite/JSON.

O workflow executa:

```bash
./gradlew :core:model:test :core:rules:test :core:inventory:test :core:combat:test :core:exploration:test :core:narrative:test :core:world:test :core:npc:test :core:faction:test :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

## Roteiro manual no Android

- [ ] Instalar o APK sobre uma versão do Módulo 8 e confirmar que o save anterior abre com inventário vazio.
- [ ] Abrir **Inventário e equipamentos** pela cena principal.
- [ ] Tocar em **Receber conjunto de teste** e confirmar nove tipos e dez unidades.
- [ ] Equipar espada, escudo, cota e bússola; conferir corpo a corpo `+1`, defesa `+5` e testes `+1`.
- [ ] Abrir **Testar ações e dados** e confirmar que o bônus `+1` da bússola aparece no modificador de equipamento.
- [ ] Abrir a arena e confirmar que os bônus aparecem no subtítulo e nas estatísticas do jogador.
- [ ] Voltar, equipar o arco e confirmar que ele ocupa as duas mãos e remove espada e escudo.
- [ ] Ferir o personagem por um fluxo de teste, usar o tônico e confirmar a redução da pilha somente quando houver vida a restaurar.
- [ ] Tentar descartar a Carta selada e confirmar a recusa.
- [ ] Equipar a mochila, usar a capacidade adicional e confirmar que ela não pode ser retirada em sobrecarga.
- [ ] Fechar o aplicativo, abrir novamente e confirmar quantidades, equipamentos e histórico.
- [ ] Executar **Verificar os Módulos 1 a 9** e confirmar todas as verificações aprovadas.
- [ ] Confirmar que o aplicativo funciona com modo avião e não solicita permissão de internet.

## Fora do escopo

O conjunto é conteúdo de prova: lojas, saque de inimigos, recompensas de missões da campanha e fabricação ainda não foram conectados. Distribuição de pontos, especializações e novas habilidades pertencem ao Módulo 10. A campanha definitiva pertence ao Módulo 14 e a arte 2.5D isométrica ao Módulo 15.

## Condição para iniciar o Módulo 10

Avançar somente depois de os 245 testes, lint, build, auditoria offline, migração 6→7 e roteiro manual essencial estarem aprovados.
