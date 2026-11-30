# Backend do Oscar App

Use Java 17 e Maven. Na pasta do backend, rode `mvn spring-boot:run`. O servidor sobe na porta 8080 e o banco H2 grava em `data/oscar.mv.db` por padrão.

Para a defesa, rode:

```sh
OSCAR_DEMO_PASSWORD='escolha-uma-senha-de-teste' mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

O perfil cria as contas `demo1` a `demo5` com a senha indicada. Use `demo1` e `demo2` para testar e reserve `demo3` e `demo4` como usuários nunca usados. A conta `demo5` já tem um voto confirmado. Configure `OSCAR_DEMO_FILME_ID` e `OSCAR_DEMO_DIRETOR_ID` antes da primeira execução se os IDs do voto inicial precisarem ser diferentes de `1`. Reiniciar o backend preserva os dados.

## Contrato com o Android

O cliente precisa guardar o cookie `JSESSIONID` do login e reenviá-lo nas chamadas autenticadas. Envie os corpos como `application/json`.

| Método e rota | Corpo | Sucesso |
|---|---|---|
| `POST /api/auth/login` | `{"login":"demo1","senha":"..."}` | `200` com `{"token":42}` |
| `GET /api/votos` | | `200` com `{"filmeId":"1","diretorId":"1"}` |
| `POST /api/votos` | `{"filmeId":"1","diretorId":"1","token":42}` | `201` com os IDs confirmados |
| `POST /api/auth/logout` | | `204` |

Os erros desses fluxos retornam um objeto JSON com `mensagem`. O código `400` indica dados inválidos, `401` indica credenciais inválidas ou sessão expirada, `404` na consulta indica ausência de voto e `409` indica voto duplicado. Se a fonte dos indicados estiver indisponível, a confirmação retorna `503`.

O Android carrega as listas dos arquivos da Academia. O backend usa os mesmos catálogos para validar os IDs na confirmação. As variáveis `OSCAR_FILMES_URL` e `OSCAR_DIRETORES_URL` permitem apontar essa validação para catálogos de teste.
