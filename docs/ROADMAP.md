# Roadmap modular

A ordem abaixo transforma a lista de requisitos em incrementos verificáveis. Os dois primeiros estão implementados.

| Módulo | Estado | Entrega testável |
|---:|---|---|
| 1 | Concluído | Base Android, personagem, navegação, cena 2D e save local |
| 2 | Concluído | Dados virtuais, dificuldades, críticos e modificadores |
| 3 | Próximo | Combate 2D por turnos, movimento, ataques, estados e IA básica |
| 4 | Pendente | Exploração, regiões, cidades, masmorras, ruínas e viagens |
| 5 | Pendente | Motor narrativo, diálogos ramificados, consequências e finais |
| 6 | Pendente | Memória persistente de decisões e estado do mundo |
| 7 | Pendente | NPCs, companheiros, objetivos, aprovação, abandono e traição |
| 8 | Pendente | Facções, reputação, conflitos e consequências políticas |
| 9 | Pendente | Inventário, equipamentos, consumíveis, missões e artefatos |
| 10 | Pendente | Progressão completa, distribuição de pontos e especializações |
| 11 | Pendente | Geração procedural de conteúdo secundário |
| 12 | Pendente | Expansão do banco offline para todos os domínios do jogo |
| 13 | Pendente | Consolidação e acessibilidade de todas as interfaces |
| 14 | Pendente | Mundo e campanha originais após estabilizar os sistemas |
| 15 | Pendente | Sprites, retratos, cenários, animação, música e efeitos |
| 16 | Pendente | Matriz completa de regressão, saves e coerência narrativa |

## Regra de avanço

Cada módulo deverá incluir:

1. regras e contratos de domínio;
2. uma interface mínima que permita usar o sistema;
3. persistência necessária para não perder o estado;
4. testes automatizados para os casos determinísticos;
5. roteiro manual para interação, áudio ou renderização;
6. compatibilidade com saves anteriores e funcionamento sem internet.

O Módulo 3 reutilizará `RuleEngine` para ataques e habilidades, mas deverá manter iniciativa, turnos, posicionamento, dano, estados e IA em um domínio próprio. Antes de criar inimigos da campanha, o combate será demonstrado com unidades de teste.
