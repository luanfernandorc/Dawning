# Dawning

Aplicativo Android para organização de rotina, atividades e compromissos. Desenvolvido em Kotlin, com interfaces em XML e persistência local usando Room.

## Requisitos

- Android Studio com suporte ao Android Gradle Plugin 8.6.0
- JDK 17
- Android SDK 34
- Gradle Wrapper 8.7 (incluído)

## Como executar

1. Baixe ou clone este repositório.
2. Abra a pasta raiz `Dawning` no Android Studio (a pasta que contém `settings.gradle.kts`).
3. Aguarde a sincronização do Gradle e a instalação das dependências.
4. Selecione um emulador ou dispositivo Android (Android 7.0 / API 24 ou superior).
5. Execute a configuração `app`.

Também é possível compilar pelo terminal, na raiz do projeto:

```bash
./gradlew assembleDebug
```

No Windows:

```bat
gradlew.bat assembleDebug
```

## Funcionalidades implementadas no código

- **Início:** resumo das atividades do dia, quantidade concluída/pendente, próximas atividades e próximos compromissos.
- **Rotina:** cadastro e exclusão de atividades; visualização diária e semanal; marcação de conclusão individual por data; indicador de progresso.
- **Calendário:** calendário mensal, seleção de datas, cadastro, edição, exclusão e pesquisa de compromissos.
- **Persistência:** dados locais armazenados com Room/SQLite.
- **Navegação:** menu inferior para alternar entre Início, Rotina e Calendário.

## Limitações conhecidas

- O formulário de compromisso permite informar minutos de antecedência para um lembrete, e esse valor é salvo no banco. **O agendamento e a exibição de notificações ainda não foram implementados.**
- Atividades de rotina podem ser cadastradas e excluídas, mas ainda não podem ser editadas pela interface.
- O formulário de atividade define a recorrência para todos os dias da semana; não há seleção de dias específicos na interface.
- A tela inicial mostra até três próximos registros de calendário, independentemente do tipo (tarefa, evento, anotação ou lembrete).
- O aplicativo usa armazenamento local no dispositivo; não há sincronização em nuvem ou conta de usuário.

## Estrutura do projeto

- `app/src/main/java`: Activities, entidades, DAOs e banco Room.
- `app/src/main/res/layout`: interfaces XML.
- `app/src/main/res/drawable`: recursos visuais.
- `gradle/libs.versions.toml`: versões dos plugins e dependências.
- `gradle/wrapper`: configuração e executável do Gradle Wrapper.

## Observação sobre validação

O arquivo recebido continha artefatos de uma compilação Android (`app-debug.apk` e classes geradas), indicando que uma variante Debug já havia sido produzida. O ZIP de entrega foi limpo para versionamento e inclui os arquivos de configuração da raiz e o Gradle Wrapper. A sincronização e uma nova compilação devem ser confirmadas no Android Studio no ambiente de desenvolvimento antes da publicação/entrega final.
