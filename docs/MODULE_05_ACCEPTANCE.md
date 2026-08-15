# Aceitação — Módulo 5

## Escopo aceito

- motor narrativo Java puro, independente da interface Android;
- histórias divididas em atos e cenas ligadas por um grafo validado;
- escolhas automáticas ou resolvidas pelo sistema de d20 existente;
- sucesso, falha e críticos conduzindo a efeitos e ramos diferentes;
- condições por marcas adicionadas por decisões anteriores;
- opções especiais visíveis apenas com a habilidade treinada;
- persuasão, intimidação, enganação, investigação e sobrevivência;
- texto de NPC com variantes condicionadas pelo histórico;
- missão com estados e cinco desfechos possíveis;
- quatro finais demonstráveis;
- tela de diálogo com opções dinâmicas, resultado do teste, missão e decisões;
- reinício isolado do ensaio sem apagar personagem ou exploração;
- persistência de cena, marcas, decisões, missão e final;
- migração compatível dos schemas 1 e 2 para o schema 3.

## Conteúdo de prova

`O Sino da Ponte` existe somente para validar o motor antes da campanha original.

| Componente | Quantidade ou regra |
|---|---|
| Atos | 2 |
| Cenas | 7 |
| Escolhas | 13 |
| Missões | 1 |
| Desfechos de missão | prova, acordo, domínio, enganação ou crise não resolvida |
| Finais | ponte reaberta, ordem de ferro, pacto nas sombras ou exílio |
| Opção especial | exige a habilidade treinada e aparece com `★` |
| Teste narrativo | d20, equipamento neutro e dificuldade declarada na opção |
| Cena final | não oferece novas escolhas; permite reiniciar o ensaio |

Os ramos permitem resolver a mesma missão por investigação, persuasão, intimidação ou mentira. Falhas registram consequências próprias e podem levar ao exílio.

## Persistência e compatibilidade

O payload passa para `schemaVersion = 3` e adiciona `NarrativeProgress`. O leitor continua aceitando:

- schema 1: preserva personagem e posição, cria exploração inicial e narrativa vazia;
- schema 2: preserva personagem e exploração, cria narrativa vazia;
- schema 3: restaura história, cena, marcas, decisões, missões e final.

A tabela SQLite não muda porque o estado versionado permanece em um único payload transacional.

## Verificações automatizadas

```bash
./gradlew :core:model:test :core:rules:test :core:combat:test :core:exploration:test :core:narrative:test :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

Os 18 testes de `:core:narrative` cobrem:

- condições obrigatórias, proibidas e contraditórias;
- referências inválidas e identificadores duplicados no grafo;
- início do ato e ativação da missão;
- exibição de opções conforme habilidades treinadas;
- sucesso crítico, falha crítica e efeitos distintos;
- rota alternativa pela testemunha;
- reação textual do NPC às provas anteriores;
- soluções por prova, persuasão, intimidação e enganação;
- falha da missão, quatro finais, retomada, bloqueio após o final e reinício.

Nove testes novos de `:core:model` cobrem missão, progresso narrativo, imutabilidade e preservação no save. Cinco testes de `:core:data` cobrem schemas 1, 2 e 3, round-trip e rejeição segura de conteúdo incompatível. Com as suítes anteriores, são **102 testes automatizados**.

A autoverificação dentro do aplicativo executa um sucesso crítico, registra duas decisões, conclui a missão, alcança um final e faz o round-trip narrativo pelo SQLite.

## Roteiro manual em aparelho ou emulador

- [ ] Criar ou continuar uma jornada e abrir **Iniciar o ensaio narrativo**.
- [ ] Confirmar ato, interlocutor, texto, missão ativa e opções disponíveis.
- [ ] Conferir que opções com `★` aparecem somente para habilidades sociais treinadas.
- [ ] Escolher uma opção com teste e conferir d20, modificador, total, alvo e consequência.
- [ ] Seguir a mercadora e alcançar o conselho por uma rota alternativa.
- [ ] Confirmar que a fala de Iara reage a prova, confiança, medo ou mentira anterior.
- [ ] Concluir ao menos dois caminhos e conferir desfechos diferentes da missão.
- [ ] Alcançar um final, fechar o processo, abrir novamente e confirmar a retomada.
- [ ] Reiniciar o ensaio e confirmar que personagem e exploração foram preservados.
- [ ] Abrir saves das versões 0.3 e 0.4 e confirmar a migração sem perda de dados.
- [ ] Executar **Verificar os Módulos 1 a 5** no menu.
- [ ] Repetir em modo avião e confirmar que nenhuma função é perdida.

## Fora de escopo

O ensaio não altera permanentemente NPCs, cidades, facções, itens ou o mapa. Companheiros, política, inventário e campanha original também permanecem fora desta entrega. O Módulo 6 criará a memória persistente do mundo sem transformar este cenário de teste na campanha final.

## Condição para iniciar o Módulo 6

O APK deve compilar, o lint e os 102 testes precisam permanecer verdes, os três schemas de save devem ser legíveis, todos os ramos precisam alcançar um final válido e nenhuma permissão de rede pode aparecer no APK.
