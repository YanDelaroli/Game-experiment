# Aceitação do Módulo 11 — geração procedural secundária

## Objetivo

Entregar geração procedural totalmente offline, reproduzível e limitada para conteúdo secundário. Este módulo não cria a campanha, não resolve missões canônicas e não avança o banco Room/SQLite do Módulo 12.

## Entrega funcional

| Categoria | Dados produzidos |
|---|---|
| Nome | nome próprio, epíteto, uso sugerido e identidade estável |
| Inimigo | arquétipo, nível, vida, defesa, ataque, dano, papel e comportamento |
| Tesouro | categoria, material, raridade, valor e propriedade fantástica |
| Pequeno evento | sinal, decisão imediata, risco e possível ganho |
| Missão secundária | contratante, objetivo, local, complicação, recompensa e solução alternativa |
| Encontro aleatório | tipo, participantes, ameaça, terreno, saída possível e distância inicial |

Todo resultado também registra bioma e nível de referência. As combinações textuais desta entrega são originais e servem como conteúdo de prova.

## Determinismo e limites

- Cada jornada recebe um `worldSeed` persistente.
- A seed de cada conteúdo é uma mistura fixa de `worldSeed`, sequência global e tipo.
- O gerador usa xorshift64* próprio, sem relógio, rede ou `java.util.Random` durante a geração.
- O contexto aceita níveis de 1 a 20 e um dos quatro biomas de prova.
- O mesmo conjunto de entradas produz objeto, identificador, texto e detalhes idênticos.
- Cada geração incrementa `nextSequence`, inclusive quando o histórico já atingiu o limite.
- O save mantém no máximo os 30 registros mais recentes; cortar o registro mais antigo não reinicia a sequência.
- Um registro aceita no máximo 12 detalhes e impõe limites de tamanho a identificadores e textos do payload.

## Persistência e migração

O payload passa para `schemaVersion = 9` e adiciona:

```text
procedural
├── worldSeed
├── nextSequence
└── history[]
    ├── sequence
    ├── type
    ├── contentSeed
    ├── contentId
    ├── title
    ├── summary
    └── details{}
```

O leitor continua aceitando os schemas 1 a 8. Para um save antigo, a migração:

1. preserva personagem, progressão, exploração, narrativa, memória, NPCs, facções e inventário;
2. deriva uma seed estável do slot, identificador do personagem e `createdAt` original;
3. inicia `nextSequence = 1` e histórico vazio;
4. grava os valores explicitamente ao salvar como schema 9;
5. não concede seed nova, não duplica conteúdo e não recalcula a sequência em leituras posteriores.

O banco SQLite continua armazenando um payload JSON versionado, portanto esta entrega não exige alteração destrutiva na tabela nem antecipa a expansão de entidades do Módulo 12.

## Interface testável

A **Oficina procedural** oferece:

- seed, total gerado, próxima sequência e ocupação do histórico;
- contexto do personagem e seleção de bioma;
- um botão para cada uma das seis categorias;
- geração em lote com uma amostra de cada categoria;
- detalhes completos do resultado mais recente;
- resumo reverso dos dez resultados mais recentes e persistência dos demais;
- retorno ao acampamento ou salvamento e retorno ao menu.

O menu principal mostra total procedural e seed da jornada. O botão Voltar do Android retorna ao acampamento, e cada alteração participa do autosave existente.

## Testes automatizados

Execute:

```bash
./gradlew :core:model:test :core:procedural:test :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Casos obrigatórios:

- [x] snapshots imutáveis e mapa de detalhes defensivo;
- [x] sequência contínua e recusa de histórico corrompido;
- [x] limite de 30 registros sem reiniciar o contador;
- [x] reprodução dos seis tipos com a mesma seed e contexto;
- [x] identidade diferente para seeds ou sequências diferentes;
- [x] escala das estatísticas de inimigo pelo nível de referência;
- [x] recusa de níveis fora de 1 a 20;
- [x] presença de estatísticas jogáveis no inimigo e solução alternativa na missão;
- [x] continuação determinística após restaurar um checkpoint;
- [x] round-trip completo do schema 9;
- [x] migração do schema 8 com seed estável e sem dupla inicialização;
- [x] compatibilidade mantida para os schemas 1 a 7;
- [x] autoverificação no aplicativo cobrindo os seis tipos e o round-trip SQLite;
- [x] manifesto sem `android.permission.INTERNET` verificado no APK.

## Roteiro manual no aparelho ou emulador

- [ ] Instalar o APK do Módulo 11 sobre uma instalação com save do Módulo 10.
- [ ] Abrir **Continuar** e confirmar que personagem, inventário e progressão foram preservados.
- [ ] Abrir **Oficina procedural** e anotar a seed, o total e a próxima sequência.
- [ ] Selecionar cada bioma e confirmar que o contexto visual muda sem consumir sequência.
- [ ] Gerar um inimigo e conferir nível, vida, defesa, ataque, dano e comportamento.
- [ ] Gerar uma missão e conferir contratante, complicação, recompensa e solução alternativa.
- [ ] Usar **Gerar uma amostra de cada tipo** e confirmar seis entradas novas.
- [ ] Salvar, encerrar o aplicativo, reabrir e confirmar seed, total, próxima sequência e histórico.
- [ ] Executar **Verificar os Módulos 1 a 11** e confirmar todos os cartões aprovados.
- [ ] Ativar modo avião, reiniciar o aplicativo e repetir uma geração sem falha ou tentativa de conexão.

## Fora do escopo

- inserir automaticamente inimigos procedurais na arena;
- entregar tesouros diretamente ao inventário;
- converter missões geradas em fatos canônicos do mundo;
- gerar atos, vilão, regiões definitivas, facções ou finais da campanha;
- substituir SQLite por Room ou expandir tabelas de domínio;
- aplicar a arte 2.5D isométrica, sprites, áudio e animações finais.

Essas integrações só poderão ocorrer nos módulos correspondentes, com regras explícitas e nova validação de migração.

## Condição para iniciar o Módulo 12

O Módulo 12 só deve começar depois que testes JVM, migração dos schemas 1 a 8, lint, build, auditoria offline e instalação manual estiverem aprovados. Qualquer falha deve ser corrigida neste módulo antes de expandir o banco offline.
