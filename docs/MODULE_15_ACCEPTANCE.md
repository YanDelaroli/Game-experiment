# Aceitação do Módulo 15 — arte, áudio e polimento 2.5D

## Escopo fechado

Este módulo substitui a apresentação geométrica principal por uma direção 2.5D isométrica, sem iniciar a matriz final de regressão do Módulo 16.

- projeção isométrica 2:1 compartilhada entre acampamento, exploração e combate;
- seleção por toque convertida de coordenadas de tela para células lógicas;
- sprites originais do aventureiro, saqueador e Rastejante do Brejo;
- cenário principal do Farol de Âmbar;
- retratos de Brann, Maelis e Vesper;
- sombras, profundidade, névoa, luz ambiente, seleção pulsante, fogo e impacto;
- trilha ambiente original em loop e seis efeitos locais;
- menu e campanha com arte integrada;
- opção para desligar áudio e opção de movimento reduzido;
- fallback geométrico quando um bitmap não puder ser decodificado.

## Estrutura e orçamento

- novo módulo Android `:core:media` sem dependência dos motores de regras;
- `IsometricProjection` e `IsometricCell` permanecem Java puro e testável;
- `FantasyArt` centraliza os identificadores e o cache de bitmaps;
- `FantasyAudio` isola `SoundPool` e `MediaPlayer`; falhas de áudio não afetam ações;
- cinco imagens WebP, uma trilha Ogg Vorbis e seis efeitos WAV PCM mono de 22.050 Hz;
- pacote completo: 313.738 bytes, abaixo do limite automatizado de 400.000 bytes;
- `scripts/generate-audio-assets.py` reproduz os áudios com fórmulas e seed locais;
- `scripts/verify-media-assets.py` valida presença, formato, duração e orçamento.

## Compatibilidade e migração

- payload de save permanece no schema 10;
- SQLite permanece na versão 2 e projeções permanecem na versão 2;
- nenhuma arte, preferência ou estado de reprodução entra no slot da jornada;
- preferências antigas recebem `audioEnabled = true` e `reducedMotion = false`;
- escala de texto e alto contraste existentes são preservados;
- manifesto continua sem `android.permission.INTERNET`.

## Verificações automatizadas

- [x] centro de cada célula retorna à mesma célula nas grades 12×8 e 8×6;
- [x] projeção ajustada permanece dentro da área solicitada;
- [x] toques externos não criam células fantasmas;
- [x] grade inválida é recusada;
- [x] cinco imagens e sete áudios existem no pacote;
- [x] WebP possui cabeçalho válido;
- [x] Ogg Vorbis ambiente e WAV PCM mono 16-bit usam 22.050 Hz e duração esperada;
- [x] orçamento total de mídia é verificado na CI;
- [x] preferências antigas recebem padrões de mídia sem alterar outras opções;
- [x] autoverificação interna decodifica arte, abre áudio e testa a projeção;
- [x] lint, testes, build e verificação do APK offline fazem parte do workflow.

## Roteiro manual no aparelho

1. Instale a atualização sobre o APK do Módulo 14 e continue um save existente.
2. Confirme que o menu mostra o Farol de Âmbar sem cortar o título ou os botões.
3. Abra o acampamento, mova o personagem e confira profundidade, sombra, fogo e som de passo.
4. Abra Exploração, toque em células nas quatro bordas e confirme que a inspeção corresponde ao losango tocado.
5. Viaje e confirme som de passo, evento e falha sem alterar a regra de movimento.
6. Abra o combate, selecione os dois inimigos e use movimento, ataque corpo a corpo e distância.
7. Confirme que barras, estados e alvos continuam legíveis sobre os sprites.
8. Abra a campanha e confira o cenário e os três retratos em orientações retrato e paisagem.
9. Desligue o áudio, volte à campanha e confirme silêncio imediato; reative e confirme a trilha.
10. Ative movimento reduzido e confirme seleção/fogo estáticos sem perder feedback textual.
11. Ative texto muito grande e alto contraste e confirme que botões e descrições continuam utilizáveis.
12. Ative modo avião, encerre o processo, reabra e repita menu, mapa, combate, áudio e save.

## Fora deste módulo

- validação manual em diferentes GPUs, densidades e versões Android;
- sessão completa de todos os cinco finais em aparelho;
- matriz de upgrades de saves antigos e decisões contraditórias;
- correções encontradas pela regressão final do Módulo 16.
