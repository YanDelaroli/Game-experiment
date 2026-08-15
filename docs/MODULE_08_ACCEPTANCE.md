# Aceitação — Módulo 8

## Escopo aceito

- três facções originais com nome, descrição, ideologia, objetivo e proposta política;
- reputação independente por facção, limitada entre -100 e +100;
- níveis hostil, desconfiada, neutra, respeitada e aliada;
- decisões com efeitos simultâneos e transparentes sobre várias facções;
- grupos de escolhas exclusivas que impedem alianças políticas contraditórias;
- conflito persistente com tensão, confronto aberto, trégua ou resolução;
- missões de facção bloqueadas por reputação e mutuamente exclusivas;
- vencedor do conflito e consequência política persistente no mundo;
- histórico sequencial de reputação, missão, conflito e desfecho;
- tela para comparar propostas, escolher aliança, executar missão e consultar consequências;
- autosave e restauração SQLite de todo o estado político;
- migração compatível dos schemas 1 a 5 para o schema 6.

## Regras políticas

| Regra | Resultado |
|---|---|
| reputação até -60 | facção hostil |
| reputação até -20 | facção desconfiada |
| reputação entre -19 e +19 | facção neutra |
| reputação a partir de +20 | facção respeitada |
| reputação a partir de +60 | facção aliada |
| reputação calculada | limitada ao intervalo de -100 a +100 |
| apoio inicial | +30 para a escolhida e -15 para cada rival |
| requisito de missão | +30 com a facção responsável |
| conclusão da missão | +40 para a aliada e -20 para cada rival |
| outra escolha do mesmo grupo | recusada sem alterar o progresso |
| missão de uma facção aceita | missões rivais tornam-se `EXCLUDED` |
| conflito resolvido | exige facção dominante participante |
| ação ou conclusão repetida | aceita sem mudança e sem novos eventos |

As reputações pertencem às facções, não aos NPCs. Portanto, aprovação pessoal e influência política podem evoluir separadamente e ser conectadas somente por uma regra narrativa futura explícita.

## Conteúdo de prova

| Facção | Proposta | Missão exclusiva | Governo resultante |
|---|---|---|---|
| Concordato da Lanterna | segurança, autoridade pública e tributos | A Carta Protegida | rotas protegidas e tributadas |
| Liga das Rotas Livres | mapas abertos e conselhos locais | Mapas para Todos | circulação livre com defesa comunitária |
| Círculo das Cinzas | mediação por segredos, favores e dívidas | O Pacto das Cinzas | paz discreta dependente de obrigações ocultas |

`A Carta da Fronteira` demonstra uma disputa entre as três propostas. Esse laboratório valida o motor e não define as facções ou o governo da campanha do Módulo 14.

## Persistência e compatibilidade

O payload passa para `schemaVersion = 6` e adiciona `factions` com:

- reputação de cada grupo;
- estado de cada missão exclusiva;
- estado, participantes e facção dominante de cada conflito;
- consequências políticas com identificador, desfecho e resumo;
- decisões políticas já resolvidas;
- histórico sequencial completo.

O leitor mantém as migrações anteriores:

- schema 1: preserva personagem e posição; inicia os sistemas posteriores vazios;
- schema 2: também preserva exploração;
- schema 3: também preserva narrativa;
- schema 4: também preserva memória do mundo;
- schema 5: também preserva NPCs e companheiros, iniciando política vazia;
- schema 6: restaura toda a fotografia e o histórico político.

Ao abrir a tela, o motor acrescenta facções, conflitos e missões definidos depois da criação do save. Reputações, alianças, vencedores e consequências já existentes são preservados.

## Verificações automatizadas

```bash
./gradlew :core:model:test :core:rules:test :core:combat:test :core:exploration:test :core:narrative:test :core:world:test :core:npc:test :core:faction:test :core:data:testDebugUnitTest :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

Os 23 testes de `:core:faction` cobrem:

- conteúdo original, participantes, requisitos e validação das definições;
- inicialização e reconciliação sem perda de reputação;
- reputações independentes e limite entre -100 e +100;
- escalada do conflito e desbloqueio por reputação;
- repetição idempotente e rejeição de aliança rival;
- missão bloqueada, aceitação e exclusão das rivais;
- conclusão, vencedor, consequência e três governos possíveis;
- fotografias anteriores imutáveis e histórico tipado contínuo;
- definições duplicadas, participantes desconhecidos e saves com alianças contraditórias.

Doze testes novos de `:core:model` cobrem níveis de reputação, conflitos, consequências, imutabilidade, validações, histórico e preservação no save. Um teste novo de `:core:data` cobre a migração do schema 5; os oito testes do codec validam todas as versões, round-trip atual e rejeição segura de conteúdo incompatível. Com as suítes anteriores, são **190 testes automatizados**.

A autoverificação no aplicativo apoia a Liga, aceita e conclui sua missão, confirma reputações +70/-35/-35, exclui missões rivais, resolve o conflito, registra o governo e faz o round-trip completo pelo SQLite.

## Roteiro manual em aparelho ou emulador

- [ ] Criar ou continuar uma jornada e abrir **Facções e política** no acampamento.
- [ ] Conferir três perfis com descrição, ideologia, objetivo e reputação neutra.
- [ ] Apoiar a Liga das Rotas Livres e confirmar reputações +30/-15/-15.
- [ ] Confirmar que o conflito passou de tensão para confronto aberto.
- [ ] Confirmar que apenas **Mapas para Todos** ficou disponível e que os outros apoios foram bloqueados.
- [ ] Aceitar a missão da Liga e confirmar que as duas missões rivais ficaram excluídas.
- [ ] Concluir a missão e confirmar reputações +70/-35/-35, Liga aliada e rivais desconfiadas.
- [ ] Confirmar conflito resolvido, Liga dominante, consequência `open-charter` e 14 eventos.
- [ ] Voltar ao menu, encerrar o processo, reabrir e conferir todo o estado político.
- [ ] Abrir saves das versões 0.3 a 0.7 e confirmar migração sem perda dos módulos anteriores.
- [ ] Executar **Verificar os Módulos 1 a 8** no menu.
- [ ] Repetir em modo avião e confirmar que nenhuma função é perdida.

## Fora de escopo

As missões não entregam itens reais e as facções não possuem armazéns, armas ou equipamentos nesta etapa. Esses sistemas pertencem ao Módulo 9. As três facções são conteúdo de prova; nomes, política definitiva e conexões com NPCs serão escritos com a campanha do Módulo 14. A arte 2.5D isométrica permanece planejada para o Módulo 15.

## Condição para iniciar o Módulo 9

O APK deve compilar, o lint e os 190 testes precisam permanecer verdes, os seis schemas de save devem ser legíveis, alianças e missões exclusivas não podem entrar em contradição, conflitos resolvidos precisam manter um único vencedor e nenhuma permissão de rede pode aparecer no APK.
