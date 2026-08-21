# Aceitação do Módulo 17 — mundo isométrico 2.5D consistente

## Escopo fechado

Este incremento melhora a apresentação existente sem acrescentar mecânicas, alterar a campanha, modificar o schema 10 do save nem migrar o SQLite v2.

- prévia do personagem renderizada como uma figura 2.5D sobre pedestal isométrico, sem cabeça circular e corpo retangular;
- doze figuras distintas cobrindo três corpos e quatro tons de pele, com penteado e cor de cabelo compostos dinamicamente;
- mesma aparência visível na criação, na ficha, no acampamento, no mapa regional e na arena;
- mapa regional com losangos extrudados, faces laterais sombreadas e objetos ordenados pela profundidade;
- carvalho, pinheiro, salgueiro e formação rochosa próprios para floresta, brejo e colinas;
- cidades, masmorras, ruínas e pontos de interesse apresentados como miniaturas arquitetônicas, sem letras dentro de círculos;
- construções não descobertas reduzidas em luminosidade, preservando a exploração e a acessibilidade;
- acampamento com árvores reais em perspectiva e observatório em ruínas;
- oito imagens e sete áudios locais, limitados conjuntamente a 750 KB;
- oito testes determinísticos para grades, seleção e limites dos atlas;
- emuladores Android API 26 e 35 verificando a troca do corpo, a descrição do mapa e toda a jornada em modo avião.

## Compatibilidade

- Android mínimo API 26 e alvo API 36;
- versão da entrega: `versionCode = 17`, `versionName = 0.17.0-module-17`;
- save permanece no schema 10, banco SQLite e projeções permanecem na versão 2;
- os quatro campos de aparência já existentes são reaproveitados;
- nenhum arquivo de arte depende de download, conta, serviço ou permissão de internet;
- preferência de texto, alto contraste, movimento reduzido e áudio permanece inalterada.

## Casos automatizados obrigatórios

1. Cada combinação de corpo e pele aponta para uma das 12 células exclusivas.
2. O aventureiro equilibrado de pele marrom ocupa coluna 1 e linha 1.
3. O aventureiro robusto de pele clara termina exatamente no limite do atlas.
4. Os quatro elementos de vegetação ocupam quadrantes diferentes.
5. Os quatro tipos de localização ocupam quadrantes diferentes.
6. Dimensões não divisíveis não criam lacunas entre colunas.
7. Atlas menores que a própria grade são recusados.
8. Aparência, vegetação ou marco ausentes são recusados.
9. Os três WebPs mantêm o sinalizador de transparência e as dimensões divisíveis esperadas.
10. A criação no emulador seleciona **Robusto** e confirma atualização da prévia 2.5D.
11. A exploração no emulador encontra o mapa com árvores e marcos em relevo.
12. A matriz completa continua executando ao menos 350 testes em 17 módulos, sem falhas.

## Roteiro visual em aparelho físico

1. Instalar a entrega 17 sobre uma versão anterior assinada com a mesma chave.
2. Abrir **Criar personagem** e alternar os três corpos e os quatro tons de pele.
3. Alternar curto, longo, trançado e raspado; verificar as cinco cores de cabelo.
4. Conferir se o mesmo visual reaparece na ficha, no acampamento, no mapa e no combate.
5. Abrir o mapa e identificar a cidade fortificada, o portal da masmorra, o observatório arruinado e a ponte.
6. Identificar carvalhos/pinheiros na floresta, salgueiros no brejo e rochas nas colinas.
7. Mover o personagem entre objetos próximos e confirmar profundidade, seleção e leitura do mapa.
8. Repetir o percurso com texto muito grande, alto contraste e movimento reduzido.
9. Ativar modo avião, encerrar o processo, reabrir e continuar um save existente.
10. Verificar aparência, desempenho e recortes em pelo menos duas densidades ou GPUs reais.

**Limite declarado:** emuladores confirmam integração e acessibilidade, mas a percepção estética, a calibragem do cabelo e a renderização de cada fabricante ainda exigem conferência humana.
