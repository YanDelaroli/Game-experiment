# Roadmap modular

A ordem abaixo transforma a lista de requisitos em incrementos verificáveis. Os dezesseis módulos originais e os três refinamentos isométricos adicionais estão implementados e possuem critérios próprios de aceitação.

| Módulo | Estado | Entrega testável |
|---:|---|---|
| 1 | Concluído | Base Android, personagem, navegação, cena 2D e save local |
| 2 | Concluído | Dados virtuais, dificuldades, críticos e modificadores |
| 3 | Concluído | Combate 2D por turnos, movimento, ataques, estados e IA básica |
| 4 | Concluído | Exploração, regiões, cidades, masmorras, ruínas e viagens |
| 5 | Concluído | Motor narrativo, diálogos ramificados, consequências e finais |
| 6 | Concluído | Memória persistente de decisões e estado do mundo |
| 7 | Concluído | NPCs, companheiros, objetivos, aprovação, abandono e traição |
| 8 | Concluído | Facções, reputação, conflitos e consequências políticas |
| 9 | Concluído | Inventário, equipamentos, consumíveis, missões e artefatos |
| 10 | Concluído | Progressão completa, distribuição de pontos, especializações e novas habilidades |
| 11 | Concluído | Geração procedural reproduzível de conteúdo secundário, com seed, limites e histórico persistente |
| 12 | Concluído | Banco SQLite v2, migração aditiva, projeções por domínio e inspeção de integridade |
| 13 | Concluído | Consolidação das interfaces, diário unificado, navegação e acessibilidade persistente |
| 14 | Concluído | Mundo e campanha originais, quatro atos, missões, consequências compartilhadas e cinco finais |
| 15 | Concluído | Arte 2.5D isométrica, retratos, cenários, animação, música e efeitos |
| 16 | Concluído | Regressão integrada, migração dos dez schemas, cinco finais, coerência narrativa e APK offline em Android API 26/35 |
| 17 | Concluído | Protagonista 2.5D configurável, árvores realistas, terreno em relevo e miniaturas isométricas para cidades, masmorras, ruínas e pontos de interesse |
| 18 | Concluído | Animações 2.5D de repouso, caminhada, ataque, dano e impacto, com colisões físicas contra árvores, fogueira, pilares, paredes, ruínas e rochas |
| 19 | Concluído | Terrenos texturizados e extrudados em 2.5D, árvores opacas, cabelos calibrados para cada corpo e fogueira isométrica detalhada |

## Regra de avanço

Cada módulo deverá incluir:

1. regras e contratos de domínio;
2. uma interface mínima que permita usar o sistema;
3. persistência necessária para não perder o estado;
4. testes automatizados para os casos determinísticos;
5. roteiro manual para interação, áudio ou renderização;
6. compatibilidade com saves anteriores e funcionamento sem internet.

O Módulo 12 mantém o payload JSON schema 9 como fonte canônica e adiciona projeções SQLite reconstruíveis para consultas por domínio. A migração v1 → v2 apenas cria tabelas e índices; o primeiro acesso deriva suas linhas dos saves existentes sem apagar ou reescrever o payload.

O Módulo 13 consolida as interfaces já funcionais, agrupa a navegação, cria um diário que agrega missões sem fundir seus escopos e adiciona texto escalável e alto contraste persistentes. Essas preferências ficam fora do slot; portanto, o payload schema 9 e o banco v2 não mudam.

O Módulo 14 cria **O Véu de Cinzas** sobre os sistemas estabilizados. O progresso da campanha ocupa um campo próprio no payload schema 10, enquanto relações, reputações e memória do mundo são compartilhadas. Saves schema 1 a 9 migram com campanha vazia; o SQLite permanece v2 e apenas reconstrói suas projeções na versão 2.

O Módulo 15 adiciona `:core:media`, projeção isométrica compartilhada, sprites, cenário, retratos, animações sutis, música e efeitos locais. Preferências antigas recebem padrões de áudio e movimento sem alterar o schema 10 nem o banco v2.

O Módulo 16 fecha a regressão sem adicionar novos sistemas: percorre exaustivamente as escolhas da campanha, confirma os cinco finais e as três missões, migra e reabre saves dos schemas 1 a 10, exercita integração entre motores e corrige decisões incompatíveis com fatos terminais. A CI instala o mesmo APK em emuladores API 26 e 35, ativa modo avião, cria uma jornada e verifica reinício, autosave, exploração, combate e campanha. Conferências em aparelhos físicos, GPUs e densidades específicas permanecem como roteiro manual explícito.

O Módulo 17 aprofunda a identidade visual solicitada: o avatar geométrico dá lugar a doze personagens realistas e cabelos compostos; árvores, rochas e construções recebem atlas transparentes próprios; o mapa passa a organizar elementos em relevo por profundidade. A mesma aparência acompanha criação, ficha, acampamento, mapa e arena sem alterar saves, banco ou regras existentes.

O Módulo 18 dá vida ao personagem com poses interpoladas e orientação nas quatro direções. Um mapa físico imutável é compartilhado entre desenho e movimentação: árvores, fogueira, pilares, paredes, ruínas e rochas não podem ser atravessados. Posições antigas sobre objetos novos são deslocadas para a célula livre mais próxima, preservando o schema 10, o SQLite v2 e todas as campanhas existentes.

O Módulo 19 substitui o chão liso por seis materiais originais com relevo, altura e faces laterais distintas. As árvores deixam de herdar a transparência das sombras ou da névoa de exploração; os penteados seguem âncoras próprias para cada corpo e pele; a fogueira passa a usar uma ilustração realista com lenha, pedras, brasas e chama animada. Tudo permanece local, preservando colisões, saves schema 10 e SQLite v2.
