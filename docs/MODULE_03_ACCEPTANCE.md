# Aceitação — Módulo 3

## Escopo aceito

- arena 2D de 8 por 6 espaços, com seleção de alvo por toque;
- jogador e dois inimigos distintos;
- rodadas com duas ações do jogador;
- movimento cardinal com limites e bloqueio de células ocupadas;
- ataques corpo a corpo e à distância resolvidos com d20;
- sucesso, falha, sucesso crítico e falha crítica reutilizados do motor de regras;
- cinco habilidades, custo de energia, cura e dano;
- sangramento, veneno e atordoamento com duração por turno;
- IA básica capaz de atacar, disparar ou avançar;
- vitória, derrota, reinício e registro de combate.

## Regras desta versão

| Componente | Regra |
|---|---|
| Turno do jogador | 2 ações; movimento ou habilidade consome 1 |
| Ataque | `1d20 + bônus de ataque + modificador de estado` contra Defesa |
| Corpo a corpo | alcance de 1 espaço |
| Ataque à distância | alcance de até 4 espaços |
| Sucesso crítico | 20 natural; dobra todo o dano rolado |
| Falha crítica | 1 natural; o ataque erra |
| Sangramento | 1 de dano no início do turno |
| Veneno | 1 de dano no início do turno e `−1` em ataques |
| Atordoamento | perde a ação ou as ações do próximo turno |
| IA | corpo a corpo se adjacente; disparo se estiver ao alcance; caso contrário avança |

O personagem usa vida e energia máximas de sua ficha. Força e treino em combate corpo a corpo afetam golpes; Agilidade e treino em ataque à distância afetam disparos; Agilidade também afeta a Defesa.

## Verificações automatizadas

```bash
./gradlew :core:model:test :core:rules:test :core:combat:test :core:exploration:test :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

Os 21 testes do núcleo de combate cobrem:

- distância e translação na grade;
- derivação das estatísticas do personagem e montagem do cenário;
- consumo de ações, bordas e ocupação de espaços;
- alcance corpo a corpo e à distância;
- 1 e 20 naturais e dano crítico dobrado;
- custo de energia, cura e remoção de estados;
- sangramento, veneno, atordoamento e penalidade de ataque;
- decisões de ataque, disparo e movimento da IA;
- renovação das ações por rodada, vitória e derrota.

Somados aos testes dos módulos anteriores, são 44 testes unitários de domínio. O menu inclui uma simulação determinística adicional que move o jogador, executa a IA e derrota um inimigo com um ataque crítico.

## Roteiro manual em aparelho ou emulador

- [ ] Criar ou continuar um personagem e abrir **Entrar na arena de combate**.
- [ ] Tocar em cada inimigo e confirmar a seleção e a ficha do alvo.
- [ ] Confirmar que cada movimento válido consome uma das duas ações.
- [ ] Tentar sair da arena ou entrar em célula ocupada e confirmar que a ação não é consumida.
- [ ] Tentar um golpe fora de alcance e depois um disparo dentro do alcance.
- [ ] Usar **Golpe lacerante** e observar o sangramento no turno inimigo.
- [ ] Usar **Disparo concussivo** e confirmar que o alvo perde a ação seguinte.
- [ ] Sofrer sangramento ou veneno, usar **Primeiros socorros** e conferir cura e remoção.
- [ ] Encerrar turnos e observar a IA atacar à distância, aproximar-se e atacar adjacente.
- [ ] Concluir uma vitória e reiniciar o treinamento.
- [ ] Executar **Verificar os Módulos 1, 2, 3 e 4** no menu.
- [ ] Repetir em modo avião e confirmar que nenhuma função é perdida.

## Fora de escopo

A arena não persiste vida, energia, posições ou inimigos e não concede experiência ou itens. Obstáculos, mapas exploráveis, encontros de campanha, inventário, recompensas e memória do mundo pertencem aos módulos posteriores.

## Condição para iniciar o Módulo 4

O APK deve compilar, o lint e os 44 testes devem permanecer verdes, o verificador não pode encontrar permissão de rede e o roteiro manual não pode revelar travamentos ou turnos impossíveis de encerrar.
