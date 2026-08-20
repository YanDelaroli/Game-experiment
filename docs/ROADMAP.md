# Roadmap modular

A ordem abaixo transforma a lista de requisitos em incrementos verificáveis. Os doze primeiros estão implementados.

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
| 13 | Próximo | Consolidação e acessibilidade de todas as interfaces |
| 14 | Pendente | Mundo e campanha originais após estabilizar os sistemas |
| 15 | Pendente | Arte 2.5D isométrica, retratos, cenários, animação, música e efeitos |
| 16 | Pendente | Matriz completa de regressão, saves e coerência narrativa |

## Regra de avanço

Cada módulo deverá incluir:

1. regras e contratos de domínio;
2. uma interface mínima que permita usar o sistema;
3. persistência necessária para não perder o estado;
4. testes automatizados para os casos determinísticos;
5. roteiro manual para interação, áudio ou renderização;
6. compatibilidade com saves anteriores e funcionamento sem internet.

O Módulo 12 mantém o payload JSON schema 9 como fonte canônica e adiciona projeções SQLite reconstruíveis para consultas por domínio. A migração v1 → v2 apenas cria tabelas e índices; o primeiro acesso deriva suas linhas dos saves existentes sem apagar ou reescrever o payload.

O Módulo 13 deverá consolidar as interfaces já funcionais, navegação, legibilidade e acessibilidade sem antecipar a campanha ou a arte final. A compatibilidade dos saves e do banco v2 continuará obrigatória.
