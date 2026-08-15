# Aceitação — Módulo 4

## Escopo aceito

- mapa 2D de 12 por 8 células, desenhado em `Canvas`;
- quatro regiões com identidade e descrição próprias;
- estradas, campinas, florestas, colinas, pântanos e água profunda;
- duas cidades, duas masmorras, duas ruínas e dois pontos de interesse;
- movimento cardinal, limites do mapa e terreno intransponível;
- tempo de viagem variável conforme o terreno de destino;
- descoberta de locais ao entrar em suas células;
- eventos aleatórios específicos de cada região;
- inspeção de células por toque, legenda, histórico e detalhes do local atual;
- persistência de posição, células visitadas, locais descobertos, horas e quantidade de eventos;
- leitura compatível dos saves criados pelos módulos anteriores.

## Regras desta versão

| Componente | Regra |
|---|---|
| Mapa | 12 colunas por 8 linhas |
| Movimento | uma célula cardinal por ação de viagem |
| Estrada | 1 hora por entrada |
| Campina | 2 horas por entrada |
| Floresta ou colinas | 3 horas por entrada |
| Pântano | 4 horas por entrada |
| Água profunda | intransponível |
| Evento | resultado 1 ou 2 em `1d6`, depois seleção entre 3 eventos da região |
| Descoberta | o local é registrado ao alcançar sua célula |

Locais não descobertos aparecem como `?`. Depois da descoberta, o mapa usa `C` para cidade, `M` para masmorra, `R` para ruína e `P` para ponto de interesse.

## Persistência e compatibilidade

O payload do save passou para `schemaVersion = 2` e grava um `ExplorationProgress` imutável. O leitor aceita o schema 1: ele preserva personagem e posição existentes e cria o progresso inicial da exploração sem apagar o slot. O codec usa a mesma implementação JSON no Android e nos testes JVM, tornando a migração reproduzível sem depender de um aparelho.

## Verificações automatizadas

```bash
./gradlew :core:model:test :core:rules:test :core:combat:test :core:exploration:test :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

Os 22 testes do núcleo de exploração cobrem:

- dimensões, regiões, terrenos e todos os tipos de local;
- busca de locais e imutabilidade das coleções;
- construção inválida de mapas e tabelas de evento;
- gatilho, seleção regional e validação da fonte de dados;
- movimento, bordas, diagonais e água profunda;
- horas, células visitadas e descobertas sem duplicação;
- eventos, retomada de progresso e limite do histórico.

Quatro testes adicionais no modelo cobrem a imutabilidade do progresso e sua separação da posição da cena anterior. Outros quatro testes de dados executam a migração real do schema 1, o ciclo completo do schema 2 e a rejeição de versões futuras ou payloads incompletos. A suíte completa possui 74 testes automatizados. A autoverificação do menu também viaja de forma determinística, gera eventos, descobre um ponto de interesse e faz o ciclo do progresso pelo SQLite.

## Roteiro manual em aparelho ou emulador

- [ ] Criar ou continuar uma jornada e abrir **Explorar o mapa da Fronteira**.
- [ ] Tocar em células de regiões e terrenos diferentes e conferir a inspeção.
- [ ] Tentar entrar em água profunda e confirmar que posição e horas não mudam.
- [ ] Viajar pela estrada e pelo pântano e conferir os custos de 1 e 4 horas.
- [ ] Alcançar um marcador `?` e confirmar a troca pelo símbolo do tipo correto.
- [ ] Examinar uma cidade, uma masmorra, uma ruína e um ponto de interesse.
- [ ] Viajar até ocorrer um evento e conferir tipo, descrição, região e histórico.
- [ ] Voltar ao menu, fechar o processo, abrir novamente e confirmar posição, horas e descobertas.
- [ ] Abrir um save criado na versão 0.3 e confirmar que personagem e posição foram preservados.
- [ ] Executar **Verificar os Módulos 1, 2, 3 e 4** no menu.
- [ ] Repetir em modo avião e confirmar que nenhuma função é perdida.

## Fora de escopo

Os locais ainda não possuem interiores. Eventos não iniciam combate, missões ou decisões e não alteram o mundo. Campanha, diálogos, finais, memória de decisões, inventário, recompensas e geração procedural pertencem aos módulos posteriores.

## Condição para iniciar o Módulo 5

O APK deve compilar, o lint e os 74 testes devem permanecer verdes, saves novos precisam restaurar o progresso, saves do schema anterior precisam continuar legíveis e nenhuma permissão de rede pode aparecer no APK.
