# Capy Messenger - Backend

Бэкенд мессенджера на основе микросервисной архитектуры. Поддерживает регистрацию и аутентификацию пользователей, приватные и групповые чаты, обмен сообщениями в реальном времени через WebSocket, управление друзьями и сквозное шифрование сообщений (E2E).

---

## Стек технологий

- **Java 21** + **Spring Boot 4.x**
- **Spring Security** + **JWT** (JJWT 0.12.6)
- **Spring WebSocket** (STOMP over SockJS)
- **Spring Data JPA** + **PostgreSQL 16**
- **Liquibase** - управление миграциями БД
- **Caddy** - reverse-proxy и маршрутизация
- **Docker / Docker Compose** - оркестрация сервисов
- **Micrometer + Prometheus** - метрики
- **SpringDoc OpenAPI** - документация API (Swagger UI)

---

## Архитектура

Проект состоит из пяти независимых микросервисов и общей библиотеки безопасности, объединённых через Caddy reverse-proxy.

```
                        ┌─────────────────────────────────────────┐
                        │              Caddy (:80)                │
                        │         (reverse proxy / router)        │
                        └──┬──────┬────────┬──────┬──────┬───────┘
                           │      │        │      │      │
                    /api/  │      │        │      │      │ /ws-chat/*
                    auth/* │      │        │      │      │
                           ▼      ▼        ▼      ▼      ▼
                        auth   chats     key   friends profile
                        :8080  :8081    :8082   :8083   :8084
                           │      │        │      │      │
                           └──────┴────────┴──────┴──────┘
                                          │
                                    PostgreSQL :5432
```

### Сервисы

| Сервис            | Порт | Описание                                                |
|-------------------|------|---------------------------------------------------------|
| `auth-service`    | 8080 | Регистрация, вход, JWT access/refresh токены            |
| `chats-service`   | 8081 | Чаты, сообщения, WebSocket (STOMP/SockJS)               |
| `key-service`     | 8082 | Хранение публичных ключей и ключей чатов (E2E)          |
| `friend-service`  | 8083 | Управление друзьями и заявками в друзья                 |
| `profile-service` | 8084 | Профили пользователей                                   |
| `security-lib`    | -    | Общая библиотека: JWT-фильтр и автоконфигурация         |

---

## Быстрый старт

### Требования

- Docker и Docker Compose
- (для локальной разработки) Java 21, Maven

### Запуск через Docker Compose

```bash
git clone https://github.com/KPAKEH-SP/capy-api
cd messanger

# Запустить все сервисы
docker compose up --build
```

После запуска API будет доступен по адресу `http://localhost:80`.

> **Важно:** перед первым запуском убедитесь, что в `auth-service/src/main/resources/application.yaml` задан секрет для JWT (`jwt.secret`).

---

## API

Все эндпоинты доступны через Caddy по соответствующим префиксам.

### Auth Service - `/api/auth`

| Метод  | Путь             | Описание                                          |
|--------|------------------|---------------------------------------------------|
| POST   | `/api/auth/register` | Регистрация нового пользователя               |
| POST   | `/api/auth/sign-in`  | Вход. Возвращает access token + refresh cookie |
| POST   | `/api/auth/refresh`  | Обновление access token по refresh cookie     |
| GET    | `/api/auth/me`       | Информация о текущем пользователе             |

Access token передаётся в заголовке `Authorization: Bearer <token>`. Refresh token хранится в HttpOnly cookie `refresh_token` (TTL 7 дней).

---

### Chats Service - `/api/chat`

| Метод  | Путь                          | Описание                              |
|--------|-------------------------------|---------------------------------------|
| GET    | `/api/chat`                   | Список чатов текущего пользователя    |
| POST   | `/api/chat/private`           | Создать приватный чат                 |
| POST   | `/api/chat/group`             | Создать групповой чат                 |
| POST   | `/api/chat/{chatId}/message`  | Отправить сообщение (REST)            |
| GET    | `/api/chat/{chatId}/messages` | История сообщений (с пагинацией)      |

#### WebSocket (STOMP over SockJS)

Подключение: `ws://localhost/ws-chat`

| Действие             | Destination                    |
|----------------------|--------------------------------|
| Отправить сообщение  | `/app/chat.{chatId}.send`      |
| Получить сообщение   | `/topic/chat.{chatId}`         |
| Уведомления          | `/user/queue/notifications`    |
| Подтверждение        | `/user/queue/delivery`         |

Аутентификация при подключении - JWT в заголовке `Authorization` или параметре подключения.

---

### Key Service - `/api/key`

Сервис управления ключами для сквозного шифрования.

| Метод  | Путь                       | Описание                                     |
|--------|----------------------------|----------------------------------------------|
| POST   | `/api/key/public`          | Зарегистрировать публичный ключ пользователя |
| GET    | `/api/key/public/{userId}` | Получить публичный ключ пользователя         |
| POST   | `/api/key/chat/{chatId}`   | Загрузить ключи чата (для участников)        |
| GET    | `/api/key/chat/{chatId}`   | Получить ключ чата для текущего пользователя |
| GET    | `/api/key/salt`            | Получить соль для текущего пользователя      |

---

### Friend Service - `/api/friends`

| Метод  | Путь                    | Описание                          |
|--------|-------------------------|-----------------------------------|
| GET    | `/api/friends`          | Список друзей                     |
| GET    | `/api/friends/requests` | Входящие заявки в друзья          |
| POST   | `/api/friends/{userId}` | Отправить заявку в друзья         |
| PUT    | `/api/friends/{userId}` | Принять заявку в друзья           |
| DELETE | `/api/friends/{userId}` | Удалить друга / отклонить заявку  |

---

### Profile Service - `/api/profiles`

| Метод  | Путь                         | Описание                       |
|--------|------------------------------|--------------------------------|
| GET    | `/api/profiles/{userId}`     | Получить профиль пользователя  |
| GET    | `/api/profiles` (bulk)       | Получить несколько профилей    |

---

## Swagger UI

Каждый сервис предоставляет документацию через SpringDoc OpenAPI:

- Auth: `http://localhost/api/auth/swagger-ui.html`
- Chats: `http://localhost/api/chat/swagger-ui.html`
- Key: `http://localhost/api/key/swagger-ui.html`
- Friends: `http://localhost/api/friends/swagger-ui.html`
- Profiles: `http://localhost/api/profiles/swagger-ui.html`

---

## Конфигурация

Конфигурация каждого сервиса задаётся через переменные окружения (уже прописаны в `docker-compose.yaml`):

| Переменная                    | Описание                          |
|-------------------------------|-----------------------------------|
| `SPRING_DATASOURCE_URL`       | JDBC URL к PostgreSQL             |
| `SPRING_DATASOURCE_USERNAME`  | Пользователь БД                   |
| `SPRING_DATASOURCE_PASSWORD`  | Пароль БД                         |
| `SERVICES_PROFILE_URL`        | URL profile-service (для auth)    |
| `SERVICES_KEY_SERVICE_URL`    | URL key-service (для chats)       |

JWT-настройки в `auth-service/src/main/resources/application.yaml`:

```yaml
jwt:
  secret: "ваш-секрет-base64"
  accessExpirationInMinutes: 15
  refreshExpirationInDays: 7
```

---

## Структура проекта

```
.
├── auth-service/        # Аутентификация и авторизация
├── chats-service/       # Чаты и сообщения (REST + WebSocket)
├── key-service/         # Управление ключами (E2E шифрование)
├── friend-service/      # Социальный граф (друзья)
├── profile-service/     # Профили пользователей
├── security-lib/        # Общая библиотека JWT-аутентификации
├── caddy/
│   └── Caddyfile        # Конфигурация reverse-proxy
├── docker-compose.yaml
└── pom.xml              # Корневой Maven multi-module POM
```

---

## Безопасность

- Все эндпоинты, кроме `/api/auth/sign-in` и `/api/auth/register`, требуют JWT.
- JWT передаётся в заголовке `Authorization: Bearer <token>`.
- Эндпоинты `/internal/**` заблокированы на уровне Caddy (HTTP 403).
- Сквозное шифрование сообщений реализовано на стороне клиента с использованием публичных ключей, хранящихся в `key-service`.

---

## Метрики

Сервисы экспортируют метрики для Prometheus через Spring Boot Actuator:

- `GET /actuator/health` - состояние сервиса (используется в healthcheck Docker)
- `GET /actuator/prometheus` - метрики Prometheus