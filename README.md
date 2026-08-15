# RPG Solo Offline

Base nativa para um RPG 2D de um jogador no Android, concebido para funcionar sem internet e evoluir em módulos pequenos e testáveis.

> Estado atual: **Módulo 1 concluído**. Os sistemas de regras, combate, exploração e campanha ainda não foram implementados.

## O que já funciona

- menu principal com nova jornada, continuação, exclusão do save e autoverificação;
- criação de personagem com nome e avatar 2D configurável;
- 6 origens, 6 atributos, 12 habilidades, 4 talentos e 4 defeitos originais;
- vida, energia, experiência, níveis e pontos de progressão;
- cena 2D em `Canvas` com movimento por grade;
- ficha do personagem;
- navegação entre telas e tratamento do botão Voltar;
- save local em SQLite, autosave da posição e restauração após reiniciar o app;
- manifesto sem a permissão `INTERNET`.

Há um único jogador real e um único slot de save nesta etapa.

## Estrutura

| Módulo | Responsabilidade |
|---|---|
| `:app` | composição, navegação e ciclo de vida |
| `:core:model` | regras de domínio e modelos imutáveis |
| `:core:data` | serialização e persistência SQLite |
| `:core:ui` | componentes visuais compartilhados e avatar 2D |
| `:feature:menu` | menu principal |
| `:feature:character` | criação e ficha do personagem |
| `:feature:game` | primeira cena 2D navegável |

Mais detalhes estão em [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). O escopo completo e a ordem dos próximos incrementos estão em [docs/ROADMAP.md](docs/ROADMAP.md).

## Compilar e testar

Requisitos:

- JDK 17;
- Android SDK Platform 36;
- Android Studio compatível ou Gradle pela linha de comando.

Execute:

```bash
./gradlew :core:model:test :app:lintDebug :app:assembleDebug
```

O APK de desenvolvimento será criado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Para instalar em um aparelho ou emulador conectado:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Depois do build, a ausência da permissão de rede também pode ser conferida com:

```bash
./scripts/verify-offline-apk.sh
```

O próprio jogo oferece **Verificar Módulo 1** no menu para testar personagem, progressão, navegação, SQLite e configuração offline no aparelho.

## Critérios desta entrega

Os critérios automatizados e o roteiro manual estão em [docs/MODULE_01_ACCEPTANCE.md](docs/MODULE_01_ACCEPTANCE.md). Cada módulo futuro deve preservar o mesmo ciclo: implementar, tornar utilizável, testar e só então avançar.
