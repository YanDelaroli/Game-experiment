# Aceitação — Módulo 1

## Escopo aceito

- projeto Android 2D modular;
- execução totalmente offline;
- telas e navegação;
- save local;
- personagem com identidade, aparência, origem, atributos, habilidades, talento e defeito;
- vida, energia e progressão básica;
- cena 2D mínima para provar a integração.

## Verificações automatizadas

Comando de referência:

```bash
./gradlew :core:model:test :core:rules:test :core:combat:test :core:exploration:test :app:lintDebug :app:assembleDebug
./scripts/verify-offline-apk.sh
```

Cobertura atual de domínio:

- validação de nome, pontos de atributo e quantidade de habilidades;
- bônus de origem, talento e defeito;
- vida e energia derivadas;
- ganho de experiência, múltiplos níveis, pontos e limite de nível;
- imutabilidade e atualização de posição do save.

O menu do app contém uma autoverificação adicional que executa um ciclo real de escrita, leitura e exclusão em SQLite.

## Roteiro manual em aparelho ou emulador

- [ ] Ativar o modo avião antes de abrir o jogo.
- [ ] Criar um personagem escolhendo exatamente 3 habilidades.
- [ ] Confirmar que pontos de atributo inválidos impedem a criação.
- [ ] Mover o personagem na cena 2D e usar **Salvar agora**.
- [ ] Fechar o processo do app, abrir novamente e tocar em **Continuar**.
- [ ] Confirmar a mesma ficha e a mesma posição.
- [ ] Girar ou redimensionar a tela e confirmar que os controles permanecem utilizáveis.
- [ ] Executar **Verificar os Módulos 1, 2, 3 e 4** e obter todas as verificações aprovadas.
- [ ] Excluir o save e confirmar que **Continuar** fica indisponível.

Os itens manuais permanecem como checklist de dispositivo; não são substituídos pelo build da CI.

## Condição para iniciar o Módulo 2

O APK deve compilar, o lint e os testes devem continuar verdes, o roteiro manual não pode revelar perda de save e nenhuma permissão de rede pode aparecer no APK.
