# Oscar App

Projeto da disciplina DS151 — Desenvolvimento para Dispositivos Móveis. O aplicativo permite votar nas categorias de filme e diretor e confirmar as duas escolhas com um token recebido no login.

## Integrantes

| Nome | GRR |
| --- | --- |
| Guilherme Gemniczak da Rocha | GRR20246173 |
| João Victor Timoteo | GRR20246658 |
| André Luiz Olmedo | GRR20152014 |

## Estrutura

| Pasta | Responsabilidade |
| --- | --- |
| [`android/`](android/) | App nativo em Kotlin, com Activities e layouts XML. Exibe os indicados do catálogo da Academia e mantém as escolhas localmente até a confirmação. |
| [`back/`](back/) | API REST em Java com Spring Boot. Autentica os usuários, emite o token de votação, valida os indicados e registra um voto por usuário. |

## Como executar

### Backend

Com Java 17, execute na pasta `back/`:

```sh
OSCAR_DEMO_PASSWORD=senha-teste ./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

O Spring sobe na porta `8080`. O H2 é embutido e grava os dados em `back/data/oscar.mv.db`. Reiniciar o servidor preserva os usuários e votos.

No IntelliJ IDEA, abra `back/` como projeto Maven e execute `com.app.oscar.OscarApplication` com o diretório de trabalho em `back/` e as variáveis `SPRING_PROFILES_ACTIVE=demo` e `OSCAR_DEMO_PASSWORD=senha-teste`.

### Android

1. Abra `android/` no Android Studio e sincronize o Gradle. O projeto usa o Android SDK 37 e tem API mínima 29.
2. Com o backend em execução, inicie um emulador no Android Studio e rode o módulo `app`. O emulador acessa o Spring em `http://10.0.2.2:8080`.
3. Se aparecer o pedido de acesso à rede local, conceda a permissão. O emulador e o backend também precisam de acesso à internet para consultar o catálogo da Academia.

## Demonstração

Na primeira execução com o perfil `demo`, as cinco contas usam a senha definida em `OSCAR_DEMO_PASSWORD`. No comando acima, a senha é `senha-teste`.

| Usuários | Uso |
| --- | --- |
| `demo1` e `demo2` | Testar uma votação nova. |
| `demo3` e `demo4` | Reservar como usuários ainda não utilizados. |
| `demo5` | Visualizar um voto já confirmado e o bloqueio de edição. |

Entre com `demo1`, anote o token exibido nas boas-vindas, escolha um filme e um diretor e abra **Confirmar voto**. Digite o token e confirme. Depois do registro, as escolhas ficam disponíveis para consulta.

## Build e testes

Execute a partir da raiz do repositório:

```sh
(cd back && ./mvnw test)
(cd android && ./gradlew :app:testDebugUnitTest :app:assembleDebug)
```

O APK de debug é gerado em `android/app/build/outputs/apk/debug/app-debug.apk`. O contrato da API está no [README do backend](back/README.md).
