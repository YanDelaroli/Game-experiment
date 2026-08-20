# Aceitação do Módulo 13 — interface e acessibilidade

## Objetivo

Consolidar as telas funcionais dos Módulos 1 a 12, tornar a navegação mais clara, oferecer um diário próprio para missões e aplicar preferências globais de legibilidade. Este incremento não cria a campanha original, não substitui a arte 2D pela direção 2.5D e não altera o contrato de persistência da jornada.

## Escopo entregue

- menu principal com acesso direto às preferências de interface;
- acampamento dividido em Jornada, Mundo e relações, Personagem e Sistema;
- rotas explícitas para criação, exploração, combate, inventário, ficha, diário, mapa e diálogos;
- diário que reúne missões narrativas, registros mundiais e tarefas de facção;
- estados e identificadores preservados por escopo, inclusive quando o mesmo identificador aparece em mais de um domínio;
- ordenação que prioriza missões em andamento e disponíveis;
- filtros para todas, ativas, resolvidas e bloqueadas;
- texto padrão, grande e muito grande;
- alto contraste aplicado pelos componentes compartilhados e por mensagens de estado;
- alvos interativos com pelo menos 48 dp;
- cabeçalhos semânticos em versões Android compatíveis;
- descrições próprias para botões direcionais, seletores, avatar, mapa e arena;
- resumo textual do estado das cenas Canvas como alternativa à leitura apenas visual.

## Persistência e compatibilidade

`UiPreferences` usa `SharedPreferences` exclusivamente para `text_scale` e `high_contrast`. Essas opções pertencem ao aparelho e não à história do personagem.

Consequentemente:

- o payload continua em `schemaVersion = 9`;
- o leitor continua aceitando os schemas 1 a 8;
- o SQLite continua na versão 2;
- a projeção relacional continua na versão 1;
- nenhum save é regravado ao mudar tamanho de texto ou contraste;
- desinstalar ou limpar os dados pode remover as preferências junto com os demais dados locais, sem corromper o formato do slot.

## Testes automatizados

Execute:

```bash
./gradlew :core:journal:test :core:ui:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Casos obrigatórios:

- [x] diário agrega missões dos três escopos;
- [x] identificadores repetidos não colidem entre narrativa e mundo;
- [x] todos os estados de missão de facção possuem tradução explícita;
- [x] missões ativas aparecem antes das resolvidas;
- [x] filtros e lista de entradas são imutáveis;
- [x] identificadores recebem títulos de reserva legíveis;
- [x] novo jogo sem missões produz diário vazio válido;
- [x] missão aberta recusa um desfecho prematuro;
- [x] preferências padrão usam texto normal e paleta regular;
- [x] as três escalas são restauráveis e crescentes;
- [x] valor de escala desconhecido retorna ao padrão sem perder o contraste;
- [x] alterações de preferência produzem fotografias imutáveis;
- [x] autoverificação no aplicativo cobre diário, texto e contraste;
- [x] CI mantém testes legados, lint, build e auditoria do APK offline.

## Roteiro manual no aparelho ou emulador

- [ ] Instalar o APK do Módulo 13 sobre uma jornada criada no Módulo 12, sem limpar os dados.
- [ ] Continuar a jornada e confirmar personagem, posição, inventário, mundo, NPCs, facções e histórico procedural.
- [ ] Abrir **Diário de missões** antes e depois de criar estados nos laboratórios narrativo, mundial e político.
- [ ] Alternar entre os quatro filtros e confirmar contagens, títulos, estados e desfechos.
- [ ] Abrir **Interface e acessibilidade** pelo menu, selecionar texto grande e voltar; encerrar e reabrir o aplicativo para confirmar a preferência.
- [ ] Ativar alto contraste e visitar menu, criação, acampamento, regras, combate, exploração, diálogo, inventário, ficha e diário.
- [ ] Ativar TalkBack ou outro leitor de tela e percorrer cabeçalhos, botões direcionais, avatar, mapa e arena.
- [ ] Aumentar o tamanho de fonte do próprio Android e confirmar que botões e textos continuam utilizáveis com rolagem.
- [ ] Executar **Verificar os Módulos 1 a 13** e confirmar todos os cartões aprovados.
- [ ] Ativar modo avião, reiniciar o aplicativo e repetir continuação, diário e troca de preferências sem tentativa de rede.

## Fora do escopo

- escrever mundo, atos, missões e finais da campanha original;
- gerar sprites, retratos, cenários, música ou efeitos;
- converter as cenas para perspectiva 2.5D isométrica;
- substituir Views programáticas por outro framework de interface;
- sincronizar preferências ou saves pela internet;
- múltiplos jogadores reais ou múltiplos slots.

## Condição para iniciar o Módulo 14

Testes JVM, lint, build, verificação do APK offline e continuidade de saves do Módulo 12 precisam permanecer aprovados. A validação com TalkBack e atualização sobre dados reais continua manual por depender de um aparelho ou emulador configurado.
