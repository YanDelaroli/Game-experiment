# Aceitação do Módulo 19 — terreno texturizado, vegetação opaca, cabelo e fogo

## Escopo fechado

- atlas original opaco com seis materiais de terreno em uma grade exata de 3 × 2;
- estrada de pedras, gramado, chão de floresta, rochas, pântano e água com aparência distinta;
- mapa regional com material recortado no losango, faces laterais extrudadas e altura própria por bioma;
- acampamento com grama, floresta e caminhos de pedra igualmente texturizados e em relevo;
- variação determinística de amostragem para evitar repetição idêntica entre células vizinhas;
- névoa de exploração aplicada somente ao chão, nunca à opacidade das árvores;
- árvores, rochas e ruínas completamente opacas após o desenho das sombras do acampamento;
- cabelo ancorado no crânio efetivo dos corpos leve, equilibrado e robusto;
- correção vertical própria para os quatro tons de pele das linhas do atlas;
- fogueira original em 2.5D com pedras, lenha, brasas, chamas e brilho discreto;
- animação do fogo compatível com a preferência de movimento reduzido;
- dez imagens e sete áudios locais, com orçamento total abaixo de 900.000 bytes;
- ausência de dependência de internet, permissões novas ou serviços externos.

## Compatibilidade

- versão da entrega: `versionCode = 19`, `versionName = 0.19.0-module-19`;
- save permanece em `schemaVersion = 10`, sem apagar campanhas anteriores;
- banco de dados permanece em SQLite v2;
- grade física, 24 obstáculos, movimento e progressão permanecem inalterados;
- mesma aparência continua disponível em criação, ficha, acampamento, mapa e combate;
- minSdk 26 e jornada validada também em Android API 35.

## Casos automatizados obrigatórios

1. Os seis materiais ocupam exatamente as seis células da grade 3 × 2.
2. O atlas de terreno mede 768 × 512 pixels, não possui transparência e é divisível pela grade.
3. O sprite da fogueira mede 384 × 352 pixels e mantém canal alfa real.
4. Colinas possuem maior espessura que estradas, e estradas possuem maior espessura que a água.
5. Todos os seis terrenos mantêm faces laterais perceptíveis.
6. A superfície das colinas é elevada, enquanto a água fica abaixo do plano base.
7. Árvores mantêm opacidade 255 antes e depois da descoberta de uma célula.
8. A névoa escurece somente o chão ainda não visitado.
9. A variante da textura é reproduzível, limitada e rejeita coordenadas inválidas.
10. O corpo leve recebe uma âncora horizontal e um raio próprios.
11. O corpo equilibrado mantém a cabeça centralizada.
12. O corpo robusto desloca e amplia o penteado para acompanhar o crânio.
13. A primeira linha do atlas recebe sua correção vertical específica.
14. As doze combinações de corpo e pele mantêm âncoras dentro da figura.
15. Estilo e cor não alteram a posição física da cabeça.
16. Aparências ou materiais ausentes são rejeitados explicitamente.
17. A matriz completa executa pelo menos 405 testes e as nove suítes críticas.
18. O APK em Android API 26 e 35 identifica terreno texturizado, fogueira detalhada, árvores visíveis, corpo robusto e colisão, integralmente em modo avião.

## Roteiro em aparelho físico

1. Instalar a entrega 19 sobre uma versão anterior assinada com a mesma chave.
2. Criar personagens leves, equilibrados e robustos para cada tom de pele.
3. Alternar entre cabelos curtos, longos, trançados e raspados e confirmar que cada penteado acompanha o centro, a altura e a largura da cabeça.
4. Entrar no acampamento e conferir o gramado detalhado, os caminhos de pedra e as faces laterais do terreno isométrico.
5. Inspecionar árvores, rochas e ruínas sobre as próprias sombras, confirmando que não parecem transparentes.
6. Observar pedras, lenha, brasas, chamas e brilho animado da fogueira.
7. Ativar movimento reduzido e confirmar que a fogueira continua visível sem oscilação temporal.
8. Abrir o mapa e comparar estrada, gramado, floresta, colinas, pântano e água.
9. Conferir que árvores em áreas ainda não visitadas permanecem sólidas e legíveis.
10. Ativar modo avião, encerrar o jogo e verificar que save, campanha, avatar e mídia continuam disponíveis.

**Limite declarado:** emuladores comprovam contratos, integração, persistência e modo avião; percepção estética, GPU, bateria e desempenho em aparelhos físicos dependem de conferência humana.
