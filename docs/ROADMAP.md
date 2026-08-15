# Roadmap modular

A ordem abaixo transforma a lista de requisitos em incrementos verificáveis. Os nove primeiros estão implementados.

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
| 10 | Próximo | Progressão completa, distribuição de pontos e especializações |
| 11 | Pendente | Geração procedural de conteúdo secundário |
| 12 | Pendente | Expansão do banco offline para todos os domínios do jogo |
| 13 | Pendente | Consolidação e acessibilidade de todas as interfaces |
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

O Módulo 10 deverá completar a progressão sem duplicar o ganho de experiência e níveis já existente. Ele deverá tornar pontos distribuíveis, adicionar especializações e novas habilidades, preservando a compatibilidade com os personagens salvos. Os itens e personagens dos laboratórios permanecem conteúdo de prova, não a campanha definitiva.
