# Aceitação do Módulo 16 — regressão final e validação offline

## Escopo fechado

Este módulo encerra o roteiro original sem adicionar mecânicas, alterar os formatos de save ou substituir a campanha existente.

- regressão integrada de personagem, progressão, equipamentos, combate, exploração e campanha;
- auditoria exaustiva de cenas, escolhas, falhas críticas, sucessos críticos, missões e finais;
- compatibilidade de todos os schemas históricos de save, com reabertura e projeção;
- proteção contra NPC morto, companheiro morto, cidade destruída e missões contraditórias;
- sessões procedurais prolongadas sem duplicação nem crescimento ilimitado;
- conferência obrigatória dos relatórios JUnit de todos os núcleos e do aplicativo;
- build, lint, mídia, manifesto offline e instalação do mesmo APK em duas versões Android;
- exercício real de interface, autoverificação, criação, movimento, save e campanha em modo avião;
- documentação transparente dos limites da execução em emuladores e do roteiro físico.

## Defeitos corrigidos na campanha

1. Iara já registrada como morta deixava disponível uma escolha que exigia sua presença.
2. Um companheiro morto podia aparecer para recrutamento quando ainda não havia relação registrada.
3. A Vila do Marco destruída ainda recebia a rota de resgate de refugiados.
4. Uma falha posterior podia tentar reduzir uma vila previamente salva ao estado comum.
5. Finais bem-sucedidos agora reconhecem uma vila já destruída sem tentar reverter esse fato.

Nenhuma correção reinicia a campanha, apaga decisões anteriores ou bloqueia os cinco finais.

## Matriz automatizada

- 17 módulos com relatórios JUnit obrigatórios, incluindo `:app:testDebugUnitTest`;
- piso de 340 testes executados, sem falhas, erros, testes ignorados ou suítes ausentes;
- `CampaignRegressionAuditTest`, `SaveCompatibilityAuditTest` e `FinalJourneyRegressionTest` obrigatórios;
- uma configuração básica percorre 906 estados e 905 escolhas/ramificações da campanha;
- os cinco finais, as 13 cenas e as três missões principais permanecem alcançáveis;
- dados críticos 1 e 20 exercitam respectivamente fracasso e sucesso;
- schemas 1, 2, 3, 4, 5, 6, 7, 8, 9 e 10 migram e reabrem sem duplicar pontos;
- 120 gerações procedurais mantêm apenas os 30 registros mais recentes;
- Android API 26 cobre o nível mínimo suportado; Android API 35 cobre uma plataforma recente;
- em cada emulador, Wi-Fi e dados são desligados e o modo avião é conferido antes e depois.

## Compatibilidade

- versão Android da entrega: `versionCode = 16`, `versionName = 0.16.0-module-16`;
- Android mínimo API 26 e alvo API 36;
- save permanece no schema 10;
- banco SQLite permanece na versão 2, com projeção na versão 2;
- manifesto continua sem `android.permission.INTERNET`;
- o save principal não é apagado nem substituído pela autoverificação.

## Fluxo comprovado nos emuladores

1. Instalar o APK debug produzido pela mesma execução da CI.
2. Ativar modo avião e desligar Wi-Fi e dados móveis.
3. Abrir o menu e executar **Verificar os Módulos 1 a 16**.
4. Exigir aprovação de todas as verificações internas.
5. Criar um personagem real, distribuir atributos e selecionar três habilidades.
6. Mover o avatar isométrico e aguardar o autosave.
7. Encerrar o processo, reabrir offline e restaurar nome e posição pelo SQLite.
8. Abrir a exploração e a arena de combate.
9. Iniciar a campanha, escolher uma rota e confirmar a cena seguinte.
10. Encerrar novamente, reabrir a jornada e confirmar que a decisão da campanha persistiu.
11. Confirmar que o modo avião continua ativo no encerramento.

## Roteiro complementar em aparelho físico

1. Instalar a versão 16 sobre um APK anterior assinado com a mesma chave e continuar o save.
2. Repetir o roteiro em modo avião, com encerramento do processo entre decisões.
3. Conferir legibilidade, rolagem, orientação, áudio e densidade na tela específica.
4. Testar mapa e seleção isométrica em pelo menos uma GPU de fabricante diferente.
5. Ativar texto muito grande, alto contraste, movimento reduzido e áudio desligado.
6. Percorrer os cinco finais em jornadas separadas e conferir diário, facções e fatos terminais.
7. Rodar uma sessão prolongada e verificar aquecimento, fluidez e reabertura do SQLite.

**Importante:** a CI executa emuladores Android reais, mas não representa fabricantes, baterias, GPUs ou aparelhos físicos não conectados ao pipeline.
