# ATM Mock Server

Мок-сервер ATM Device Registry API (v1.0.1), реализованный на Spring Boot 3.3 и генерирующий правдоподобные случайные данные.

## Запуск

```bash
./gradlew bootRun
```

## Документация

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Спецификация лежит в `api.yaml`. DTO генерируются задачей `openApiGenerateModels` и используются приложением при запуске.
