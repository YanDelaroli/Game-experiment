# Aceitação — Módulo 2

## Escopo aceito

- dados virtuais de d4, d6, d8, d10, d12 e d20;
- testes de ação com d20;
- seis faixas de dificuldade;
- sucesso, falha, sucesso crítico e falha crítica;
- modificadores de atributo efetivo, habilidade treinada, equipamento e condições;
- condições positivas e negativas acumuláveis;
- tela interativa acessível pela cena 2D;
- resultado com cálculo e margem inteiramente visíveis.

## Regras desta versão

| Componente | Regra |
|---|---|
| Dado de ação | `1d20` |
| Modificador de atributo | atributo efetivo − 2 |
| Habilidade treinada | `+2` |
| Equipamento | de `−2` a `+2` |
| Condições | soma de todas as condições ativas |
| Sucesso | total igual ou superior ao alvo |
| Sucesso crítico | 20 natural, independentemente do total |
| Falha crítica | 1 natural, independentemente do total |

Alvos disponíveis: 6, 9, 12, 15, 18 e 22. Os nomes e textos são originais deste projeto.

## Verificações automatizadas

```bash
./gradlew :core:model:test :core:rules:test :core:combat:test :core:exploration:test :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

Os 14 testes do núcleo cobrem:

- limites de todos os dados e repetição por semente;
- cópia defensiva das condições;
- cálculo combinado de todos os modificadores;
- habilidade não treinada;
- bônus de origem no atributo efetivo;
- sucesso exatamente no alvo e falha abaixo dele;
- prioridade de 1 e 20 naturais;
- rejeição de uma fonte de dados inválida.
- reutilização da classificação de resultados por outros sistemas.

## Roteiro manual em aparelho ou emulador

- [ ] Criar ou continuar um personagem.
- [ ] Na cena, abrir **Testar ações e dados**.
- [ ] Alternar entre habilidade treinada e não treinada e conferir a prévia.
- [ ] Mudar a dificuldade e confirmar o novo alvo.
- [ ] Combinar condições positivas e negativas e conferir a soma.
- [ ] Rolar várias ações e conferir dado, modificadores, total e margem.
- [ ] Usar cada dado do rolador livre e confirmar que o valor respeita seus lados.
- [ ] Executar **Verificar os Módulos 1, 2, 3 e 4** no menu.
- [ ] Repetir em modo avião e confirmar que nenhuma função é perdida.

## Fora de escopo

O Módulo 2 isoladamente não contém iniciativa, ataques, dano, consumo de energia, estados de combate, inimigos ou IA. Esses elementos foram acrescentados pelo Módulo 3 sem alterar as regras aceitas aqui.
