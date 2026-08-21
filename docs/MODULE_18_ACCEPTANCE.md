# Aceitação do Módulo 18 — animações 2.5D e colisões do cenário

## Escopo fechado

Este incremento acrescenta animação e obstáculos físicos ao mundo existente, sem modificar a campanha, o schema 10 dos saves, o SQLite v2 ou as regras dos demais motores.

- repouso com respiração sutil na criação, na ficha, no acampamento e nas cenas isométricas;
- caminhada interpolada com orientação norte, sul, leste e oeste;
- ataques, dano e impacto contra obstáculos com poses temporárias próprias;
- 24 objetos físicos no acampamento: seis árvores, uma fogueira, três pilares, 11 segmentos de parede, uma ruína e duas formações rochosas;
- desenho e movimentação consultando o mesmo mapa de ocupação, sem objetos visuais atravessáveis;
- limites e movimentos inválidos recusados sem alterar posição, autosave ou texto de coordenadas;
- mensagem acessível informando qual árvore, fogueira, pilar, parede, ruína ou rocha bloqueou a passagem;
- pilares e paredes renderizados como prismas isométricos com faces, iluminação e sombra;
- movimentação livre preservada no mapa regional, onde árvores indicam biomas e não impedem acesso às missões;
- posição histórica sobre objeto recém-introduzido deslocada de forma determinística para a célula livre mais próxima;
- preferência de movimento reduzido removendo interpolação, oscilações, impacto e transformações;
- 34 testes novos: 16 para o mapa físico, 12 para animações e seis para o layout do cenário;
- emuladores Android API 26 e 35 confirmando a colisão com um pilar e a persistência do movimento livre em modo avião.

## Compatibilidade

- Android mínimo API 26 e alvo API 36;
- versão da entrega: `versionCode = 18`, `versionName = 0.18.0-module-18`;
- save permanece no schema 10; banco SQLite e projeções permanecem na versão 2;
- os atlas existentes são reaproveitados sem ampliar o pacote de mídia;
- nenhum bitmap, som, animação ou regra exige rede, conta ou serviço externo.

## Casos automatizados obrigatórios

1. Todas as seis categorias de obstáculo recusam a ocupação de sua célula.
2. Movimento livre avança exatamente uma célula cardinal.
3. Movimento bloqueado mantém posição e identifica o objeto encontrado.
4. Limites do cenário, diagonais e obstáculos sobrepostos são recusados.
5. A cópia externa da lista de obstáculos não modifica o mapa imutável.
6. Um save situado sobre uma árvore é reposicionado para a célula livre mais próxima.
7. As seis árvores desenhadas possuem colisão física correspondente.
8. A fogueira, a ruína, os pilares, as paredes e as rochas pertencem à mesma grade.
9. A posição inicial e o caminho imediatamente à direita continuam acessíveis.
10. O pilar acima da posição inicial bloqueia o personagem sem alterar as coordenadas.
11. Caminhada começa na posição anterior, interpola o deslocamento e termina em repouso.
12. As quatro direções selecionam orientação e espelhamento isométricos coerentes.
13. Ataque, dano e impacto produzem poses distintas e retornam automaticamente ao repouso.
14. Movimento reduzido elimina deslocamentos, rotação e interpolação visual.
15. Nova ação substitui a animação anterior sem modificar estado persistente.
16. A matriz completa executa ao menos 385 testes, incluindo as sete suítes críticas.
17. O APK instalado em Android API 26 e 35 identifica o pilar, mantém a posição e salva um passo livre posterior sem internet.

## Roteiro em aparelho físico

1. Instalar a entrega 18 sobre uma versão anterior assinada com a mesma chave.
2. Abrir um save antigo, inclusive um que terminava sobre árvore, parede ou pilar agora sólidos.
3. Confirmar que o personagem reaparece na célula livre mais próxima e que a jornada permanece intacta.
4. Criar outra jornada e observar a respiração da prévia ao trocar corpo, pele, penteado e cor.
5. Andar nas quatro direções e conferir espelhamento, transição suave, sombra e profundidade.
6. Tentar atravessar cada árvore, fogueira, pilar, parede, ruína e formação rochosa; verificar posição estável e mensagem acessível.
7. Abrir o mapa regional e confirmar que áreas de floresta continuam navegáveis e que água profunda permanece bloqueada.
8. Na arena, executar movimentos, ataque corpo a corpo, disparo e turno inimigo; conferir caminhada, avanço de ataque e impacto de dano.
9. Ativar movimento reduzido, repetir os mesmos passos e confirmar que as poses ficam estáticas sem desativar a colisão.
10. Ativar modo avião, encerrar o processo, reabrir e confirmar personagem, posição, campanha e configurações.

**Limite declarado:** emuladores comprovam integração, persistência e colisão; fluidez, GPU, densidade, bateria e percepção estética em aparelhos físicos dependem de conferência humana.
