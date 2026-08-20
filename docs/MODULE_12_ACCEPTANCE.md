# Aceitação do Módulo 12 — banco de dados offline

## Objetivo

Expandir a persistência SQLite para tornar personagem, inventário, estado do mundo, NPCs, missões, facções e histórico consultáveis por domínio, sem perder compatibilidade com qualquer payload aceito nos Módulos 1 a 11. Este incremento não altera o conteúdo do save para um schema 10 e não antecipa a consolidação visual do Módulo 13.

## Estratégia de compatibilidade

- `game_saves.payload` continua sendo a fonte canônica e permanece em `schemaVersion = 9`.
- O codec continua aceitando os schemas 1 a 8 e preenchendo somente os domínios que ainda não existiam na versão lida.
- O arquivo SQLite passa de `DATABASE_VERSION = 1` para `2`.
- A migração v1 → v2 contém apenas `CREATE TABLE IF NOT EXISTS` e `CREATE INDEX IF NOT EXISTS`.
- Não há `DROP`, `DELETE`, `ALTER` da tabela canônica nem regravação do payload durante `onUpgrade`.
- O primeiro acesso localiza projeções ausentes, decodifica o payload existente e reconstrói os índices.
- Uma projeção guarda o `updated_at` do save e a versão do projetor; divergências são reconstruídas automaticamente.

Assim, atualizar o APK do Módulo 11 preserva o mesmo slot e todos os schemas 1 a 9 que o leitor atual consegue restaurar.

## Estrutura SQLite v2

| Tabela | Responsabilidade |
|---|---|
| `game_saves` | payload JSON canônico, criação e última atualização |
| `save_projection_index` | versão e atualização da fotografia relacional |
| `save_characters` | identidade, origem, nível, XP, vida e energia |
| `save_inventory_items` | itens possuídos ou descobertos e suas quantidades |
| `save_equipment` | item por slot de equipamento |
| `save_world_facts` | exploração, cidades, NPCs, itens, decisões, política e seed procedural |
| `save_npcs` | estado no mundo, aprovação, relação e situação como companheiro |
| `save_quests` | missões narrativas, globais e de facção com escopos independentes |
| `save_factions` | reputação e nível de relação por facção |
| `save_decision_history` | histórico narrativo, mundial, pessoal, político, de inventário e procedural |

Todas as tabelas derivadas referenciam o slot com `ON DELETE CASCADE`. As chaves compostas evitam duplicação de item, missão, fato ou sequência dentro do mesmo domínio.

## Atomicidade e recuperação

Uma gravação:

1. codifica e valida o payload antes de abrir a transação;
2. deriva toda a fotografia relacional em memória;
3. substitui o registro canônico;
4. substitui todas as projeções do slot;
5. grava o marcador de versão por último;
6. confirma a transação apenas se todas as etapas forem concluídas.

Qualquer exceção desfaz payload e projeções juntos. As projeções são sempre reconstruíveis e nunca participam da desserialização da jornada, evitando que um índice desatualizado destrua o save.

## Interface testável

A opção **Inspecionar banco offline**, no acampamento, oferece:

- resultado global de integridade;
- versão do banco e da projeção;
- confirmação do payload schema 9;
- contagem de personagem, itens, slots, fatos, NPCs, missões, facções e histórico;
- explicação da migração v1 → v2;
- lista de divergências, se houver;
- nova validação sob demanda.

A autoverificação cria um slot temporário rico, grava, inspeciona, restaura e apaga esse slot sem alterar a jornada principal.

## Testes automatizados

Execute:

```bash
./gradlew :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Casos obrigatórios:

- [x] plano v1 → v2 contém todas as tabelas requeridas e nenhuma instrução destrutiva;
- [x] criação nova ordena a tabela canônica antes das tabelas com chave estrangeira;
- [x] caminhos de downgrade, salto desconhecido ou versão zero são recusados;
- [x] save rico projeta personagem, itens, equipamentos, mundo, NPCs, missões e facções;
- [x] seis históricos de domínio mantêm sequências independentes;
- [x] NPC presente apenas no mundo não recebe uma relação inventada;
- [x] missões iguais podem coexistir nos escopos narrativo, mundial e político;
- [x] projeção é determinística e suas coleções são imutáveis;
- [x] novo jogo vazio ainda gera índices mínimos válidos;
- [x] relatório só aprova quando payload, versão e contagens são coerentes;
- [x] round-trip do payload schema 9 permanece coberto;
- [x] migrações dos schemas 1 a 8 permanecem cobertas;
- [x] autoverificação no aplicativo grava e inspeciona o SQLite v2;
- [x] manifesto sem `android.permission.INTERNET` é verificado no APK.

## Roteiro manual no aparelho ou emulador

- [ ] Instalar o APK do Módulo 11, criar ou continuar uma jornada e gerar dados em todos os laboratórios.
- [ ] Instalar o APK do Módulo 12 sobre a mesma aplicação, sem limpar os dados.
- [ ] Abrir **Continuar** e confirmar personagem, progressão, exploração, narrativa, mundo, NPCs, facções, inventário e conteúdo procedural.
- [ ] Abrir **Inspecionar banco offline** e confirmar **Save e índices coerentes**, SQLite v2 e projeção v1.
- [ ] Comparar as contagens exibidas com os domínios preenchidos da jornada.
- [ ] Alterar inventário ou mundo, aguardar o autosave e usar **Validar novamente**.
- [ ] Encerrar e reabrir o aplicativo; confirmar que o inspetor continua aprovado.
- [ ] Executar **Verificar os Módulos 1 a 12** e confirmar todos os cartões aprovados.
- [ ] Apagar a jornada pelo menu, criar outra e confirmar que não há registros do slot anterior.
- [ ] Ativar modo avião e repetir salvamento, inspeção e restauração sem tentativa de conexão.

## Fora do escopo

- substituir SQLite por Room;
- usar as projeções como segunda fonte de verdade;
- múltiplos jogadores reais, sincronização em nuvem ou contas;
- redesign consolidado e acessibilidade de todas as telas;
- campanha, arte 2.5D, áudio e polimento final.

## Condição para iniciar o Módulo 13

Testes JVM, migrações de payload, contrato SQL, lint, build, auditoria offline e instalação sobre o Módulo 11 precisam permanecer aprovados. A verificação física continua manual por depender de um aparelho ou emulador com os dados da versão anterior.
