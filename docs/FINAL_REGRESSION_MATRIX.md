# Matriz final de regressão — O Véu de Cinzas

| Domínio | Cenário automatizado | Invariante exigida | Evidência |
|---|---|---|---|
| Personagem | Atributos, três habilidades, talento, defeito, vida e energia | Criação válida e identidade restaurável | Testes de modelo, autoverificação e criação API 26/35 |
| Aparência 2.5D | Doze corpos/peles, quatro penteados, árvores e construções isométricas | Atlas transparentes, células exclusivas e corpo alterado na interface | `IsometricSpriteAtlasTest`, autoverificação e criação API 26/35 |
| Cabelo adaptativo | Corpos leve, equilibrado e robusto combinados com quatro tons de pele | Posição e volume do penteado acompanham o crânio real de cada figura | `IsometricCharacterAnchorsTest`, autoverificação e criação robusta API 26/35 |
| Terreno 2.5D | Estrada, gramado, floresta, colinas, pântano e água no mapa e no acampamento | Seis texturas opacas, variação estável, faces extrudadas e altura própria | `IsometricTerrainVisualsTest`, verificador de mídia e abertura API 26/35 |
| Vegetação e fogo | Árvores antes da descoberta, sombras locais e fogueira com pedras, lenha e brasas | Árvores permanecem totalmente opacas e a fogueira preserva transparência verdadeira | `IsometricTerrainVisualsTest`, verificador de mídia e autoverificação API 26/35 |
| Animação 2.5D | Repouso, caminhada, ataque, dano, impacto, quatro direções e acessibilidade | Poses temporárias nunca alteram mecânicas; movimento reduzido remove interpolação | `IsometricAnimationTest` e autoverificação API 26/35 |
| Colisões físicas | Árvores, fogueira, pilares, paredes, ruínas, rochas, limites e save legado | Obstáculos não são atravessados; texto, estado e autosave mantêm a mesma posição | `WorldCollisionMapTest`, `IsometricCampLayoutTest` e bloqueio real API 26/35 |
| Regras | D20, dificuldade, modificadores e resultados críticos | Falha com 1, sucesso com 20 e modificadores explícitos | `:core:rules:test` e auditoria exaustiva |
| Combate | Especialização, arco de duas mãos, armadura e habilidades | Bônus acumulados, disparo e primeiros socorros disponíveis | `FinalJourneyRegressionTest` e abertura da arena |
| Exploração | Três movimentos com eventos e retomada | Visitas, local descoberto e histórico preservados | Regressão integrada e abertura do mapa |
| Campanha | Percurso de cada escolha disponível e de ambos os críticos | 13 cenas, três missões e cinco finais sem beco sem saída | `CampaignRegressionAuditTest` |
| Interrupção | Recriar o motor após cada decisão | A mesma campanha continua até o final correto | Regressão integrada e reinício real no emulador |
| Missões | Missões da campanha, narrativa, mundo e facções | Escopos permanecem independentes e finais não deixam missão ativa | Auditoria, diário e projeção |
| NPCs | Iara, Brann, Maelis e Vesper marcados como mortos | Ninguém ressuscita e companheiro morto não aparece | Auditoria de legados e testes da campanha |
| Cidades | Vila previamente destruída ou salva | Destruição é terminal e estado salvo não é rebaixado | Regressão específica de fatos irreversíveis |
| Finais | Guardar, destruir, reivindicar, libertar e entregar | Todos são alcançáveis; final concluído não pode ser trocado | Auditoria dos cinco finais e reabertura |
| Inventário | Arma de duas mãos e armadura coexistindo | Slots, defesa e ataque combinam sem duplicar equipamento | Regressão integrada e `:core:inventory:test` |
| Progressão | Nível 5, atributos, Medicina e especialização | Pontos consumidos corretamente e habilidades efetivas na arena | Regressão integrada e migração histórica |
| Procedural | 120 gerações, checkpoint e retomada determinística | Histórico limitado a 30 e sequência sem repetição | `FinalJourneyRegressionTest` |
| Saves | Reconstruir os schemas históricos 1 a 10 | Identidade, domínios disponíveis e reabertura canônica estáveis | `SaveCompatibilityAuditTest` |
| SQLite | Projeções, histórico, missões, inventário e campanha | Schema 10, banco v2, projeção v2 e integridade verificável | Autoverificação dentro do APK API 26/35 |
| Interface | Navegação, criação, mapa, combate e campanha | Telas abrem e decisões persistem após encerrar o processo | `smoke-android-emulator.py` |
| Mídia | Arte WebP, trilha Ogg e efeitos PCM | Formatos locais, orçamento e abertura dos recursos | `verify-media-assets.py` e autoverificação |
| Modo offline | Modo avião com Wi-Fi e dados desligados | Jornada completa funciona sem rede; manifesto sem INTERNET | Emuladores API 26/35 e `verify-offline-apk.sh` |
| Execução | XML JUnit de 17 módulos e nove suítes críticas | Pelo menos 405 testes; nenhum ausente, falho ou ignorado | `verify-test-reports.py` |

## O que ainda requer aparelho físico

- instalação sobre uma versão já presente em um dispositivo de verdade;
- GPU, densidade, orientação e recortes específicos de cada fabricante;
- experiência tátil, leitores de tela e ajustes reais de acessibilidade;
- comportamento de alto-falante, Bluetooth, bateria e interrupções do sistema;
- aquecimento, fluidez e consumo durante uma sessão prolongada;
- conferência manual dos cinco finais em jornadas independentes.

A ausência desses aparelhos não é apresentada como execução física concluída: a evidência automatizada corresponde explicitamente aos emuladores Android API 26 e 35.
