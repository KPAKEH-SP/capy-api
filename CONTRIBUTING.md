# Code Styles & Contribution Guide

## Структура микросервиса

Каждый микросервис обязан содержать следующие пакеты:
- `controller` - REST-контроллеры
- `service` - бизнес-логика
- `entity` - JPA-сущности
- `dto` - data transfer objects (объекты передачи данных)
- `exception` - кастомные исключения
- `exceptionHandler` - GlobalExceptionHandler
- `security` - SecurityConfig
- `config` - прочие конфигурации (OpenApi, RestController и т.д.)

## DTO

- Использовать `record` для всех DTO (запросы и ответы)
- Не использовать Lombok-классы (`@Data`, `@Builder`) для DTO
- Именование: суффикс `Request` для входящих, `Response` для исходящих

## Entity (Сущности)

- Аннотация `@Getter`, `@Setter`, `@NoArgsContructor` (не `@Data` - во избежание проблем с `equals/hashcode` в JPA)
- `@Id` без `@GeneratedValue` если ID приходит извне (например, userId из auth-service)
- `@Id` с `@GeneratedValue(strategy = GenerationType.UUID)` если ID генерируется в этом сервисе

## Исключение

- Каждое бизнес-исключение - отдельный класс, наследник `RuntimeException`
- Все исключения обрабатываются в `GlobalEsceptionHandler`
- `GlobalEsceptionHandler` использует единый `buildResponse(HttpStatus, String)` метод
- формат ответа на ошибку:
```json
{
  "timestamp": "...",
  "status": 404,
  "error": "Not Found",
  "message": "..."
}
```
- Не совмещать `@ResponseStatus` и `@ResponseEntity` на одном методе

## Контроллеры

- Не использовать `ResponseEntity<?>` - всегда указывать конкретный тип
- Не объявлять `throws` в сигнатурах методов контроллера
- `@RestController` + `@RequestMapping` на уровне класса

## Security

- Все сервисы используют `security-lib` для JWT-фильтрации
- `SecurityConfig` открывает `/actuator/**`, `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`
- Внутренние эндпоинты (`/internal`) открыты без JWT, но закрыты на уровне Caddy (`respond 403`)
- Сессии: `STATELESS`

## Репозитории

- Не добавлять `@Repository` на интерфейсы `JpaRepository` - Spring Data создает прокси-объекты автоматически
- Не дублировать методы, которые уже есть в `JpaRepository` (например, `findById`)

## application.yaml

Обязательные секции в каждом сервисе:
```yaml
server:
  port: 80**
  shutdown: graceful

management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus
  endpoint:
    health:
      probes:
        enabled: true

spring:
  lifecycle:
    timeout-per-shutdown-phase: 20s
  jpa:
    hibernate:
      ddl-auto: none
    show-sql: true
  liquibase:
    enabled: true

jwt:
  secret: "..."
```

## docker-compose

- Каждый сервис имеет `healthcheck` через `actuator/health`
- Сервисы зависят друг от друга через `condition: service_healthy`
- Имя сервиса в `docker-compose` должно совпадать с именем хоста в `application.yaml` и `Caddyfile`
- Секреты передаются через `environment`, не хардкодятся в `application.yaml` для прода

## Порты сервисов

| Сервис          | Порт |
|-----------------|------|
| auth-service    | 8080 |
| chats-service   | 8081 |
| key-service     | 8082 |
| friends-service | 8083 |
| profile-service | 8084 |
