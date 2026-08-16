# Aceitação do Módulo 10 — progressão, especializações e habilidades

## Escopo concluído

Este incremento completa a progressão do personagem sem criar a campanha antecipadamente. A experiência e a curva de 20 níveis do Módulo 1 foram preservadas; `:core:progression` acrescenta distribuição validada, catálogo de especializações, bônus derivados e habilidades liberadas. `:feature:progression` torna todo o sistema utilizável e persistente no Android.

## Recompensas por nível

| Marco | Recompensa |
|---|---|
| Todo nível conquistado | 1 ponto de atributo |
| Níveis pares | 1 ponto de habilidade |
| Níveis múltiplos de 3 | 1 ponto de talento |
| Níveis 5, 10, 15 e 20 | 1 ponto de especialização |

O atributo base pode chegar a 10. Treinamentos e talentos não podem ser comprados novamente. O talento inicial permanece identificável, enquanto novos talentos formam um conjunto acumulável; Casca Grossa, Fôlego Extra e Aprendiz Veloz continuam produzindo seus efeitos reais depois de aprendidos.

## Especializações de prova

Todas exigem nível 5, atributo efetivo 4 e a habilidade indicada:

| Caminho | Requisitos específicos | Bônus | Habilidade liberada |
|---|---|---|---|
| Vanguarda | Força e Combate direto | +5 vida, +1 corpo a corpo, +1 defesa | Golpe lacerante |
| Desbravador | Percepção e Sobrevivência | +1 distância, +1 testes | Disparo concussivo |
| Sábio das Runas | Intelecto e Conhecimento | +5 energia, +1 testes | Surto rúnico |
| Arauto | Presença e Persuasão | +2 testes | Palavra de comando |

Golpe corpo a corpo e Disparo à distância são ações básicas. Primeiros socorros é liberado ao treinar Medicina. A arena recusa habilidades avançadas bloqueadas sem consumir ação ou energia; os botões correspondentes também permanecem desabilitados. Surto rúnico e Palavra de comando ficam registrados no perfil de progressão, enquanto os bônus passivos de seus caminhos já entram nos sistemas existentes.

## Integrações verificáveis

- bônus de vida, energia, defesa e ataque alteram as estatísticas criadas para a arena;
- Golpe lacerante, Disparo concussivo e Primeiros socorros só entram na lista permitida quando liberados;
- bônus de testes aparece como modificador próprio de **Progressão**, separado do equipamento;
- a ficha mostra os quatro saldos, múltiplos talentos, especializações e habilidades liberadas;
- a tela de progressão recebe XP de prova, mostra requisitos e salva cada compra pelo autosave;
- ganhar nível restaura vida e energia, e elevar Vigor, Intelecto ou Presença preserva o dano ou gasto existente ao aumentar o máximo;
- operações recusadas não alteram o perfil imutável.

## Persistência e migração

O payload passa para `schemaVersion = 8` e acrescenta ao personagem:

- `talents`;
- `specializations`;
- `unspentSkillPoints`;
- `unspentSpecializationPoints`.

O campo legado `talent` permanece como escolha inicial. O leitor continua aceitando os schemas 1 a 7. Ao migrar um save antigo, concede `nível / 2` pontos de habilidade e `nível / 5` pontos de especialização, usando divisão inteira. Após o primeiro save em schema 8, os valores ficam explícitos e uma nova leitura não os concede de novo. Atributos, talentos e pontos antigos são preservados sem recalcular ou duplicar suas moedas.

## Validação automatizada

A suíte possui 268 testes JUnit: 258 testes Java puros e 10 testes do codec Android. Os casos novos cobrem:

- agenda de recompensas até o nível 5 e cálculo retroativo até o nível 20;
- gasto de atributo com limite, recursos e perfil imutável;
- acúmulo de talentos e efeito do Aprendiz Veloz aprendido depois da criação;
- treinamento, duplicidades e liberação de Primeiros socorros;
- requisitos, compra e composição de múltiplas especializações;
- catálogo completo e bônus tipados;
- bloqueio de habilidades avançadas no motor de combate;
- aplicação de bônus na arena e em testes de ação;
- migração do schema 7 para o 8 sem concessão duplicada;
- round-trip de talentos, treinamentos, especializações e saldos.

O workflow executa:

```bash
./gradlew :core:model:test :core:rules:test :core:inventory:test :core:progression:test :core:combat:test :core:exploration:test :core:narrative:test :core:world:test :core:npc:test :core:faction:test :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

## Roteiro manual no Android

- [ ] Instalar o APK sobre uma versão do Módulo 9 e confirmar que o save anterior abre.
- [ ] Em um personagem antigo de nível 2 ou maior, conferir o ponto de habilidade retroativo; em nível 5 ou maior, conferir também especialização.
- [ ] Fechar e abrir novamente e confirmar que os pontos não foram duplicados.
- [ ] Abrir **Evoluir personagem** no acampamento.
- [ ] Receber 700 XP em um personagem novo e confirmar nível 5, 4 atributos, 2 habilidades, 1 talento e 1 especialização disponíveis.
- [ ] Tentar comprar um caminho sem requisitos e confirmar o bloqueio legível.
- [ ] Elevar Percepção até 4, manter Sobrevivência treinada e aprender Desbravador.
- [ ] Treinar Medicina e aprender um segundo talento.
- [ ] Abrir **Testar ações e dados** e confirmar o modificador de Progressão `+1`.
- [ ] Abrir a arena e confirmar Disparo concussivo e Primeiros socorros liberados, mas Golpe lacerante bloqueado.
- [ ] Abrir a ficha e confirmar talentos, especialização, habilidades e saldos.
- [ ] Fechar o aplicativo, abrir novamente e confirmar todo o perfil.
- [ ] Executar **Verificar os Módulos 1 a 10** e confirmar todas as verificações aprovadas.
- [ ] Confirmar funcionamento em modo avião e ausência de solicitação de internet.

## Fora do escopo

Os botões de XP e os quatro caminhos são conteúdo de prova. Recompensas vindas de missões, inimigos e campanha serão conectadas quando esses conteúdos definitivos existirem. Ações exclusivas de Surto rúnico e Palavra de comando também dependem dos encontros e diálogos que as utilizarão. Geração procedural pertence ao Módulo 11, a campanha ao Módulo 14 e a arte 2.5D isométrica ao Módulo 15.

## Condição para iniciar o Módulo 11

Avançar somente depois de os 268 testes, lint, build, auditoria offline, migração 7→8 e roteiro manual essencial estarem aprovados.
