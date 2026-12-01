# Forum

Бэкенд для форума (или сайта статей), написанный на **Java 21** и **Spring Boot**. 
Проект реализует REST API с полноценной JWT-аутентификацией, ролевой моделью доступа, валидацией данных и покрытием интеграционными тестами.

## Стек технологий

* **Язык:** Java 21
* **Фреймворк:** Spring Boot 4 (Web MVC, Security, Validation)
* **Работа с БД:** JDBC (`JdbcTemplate`, `NamedParameterJdbcTemplate`), чистый SQL
* **Миграции:** Flyway
* **База данных:** PostgreSQL 15+
* **Тестирование:** JUnit 5, Mockito, AssertJ, Testcontainers (PostgreSQL), Spring Boot Test
* **Сборка:** Maven
* **Контейнеризация:** Docker (для тестов и запуска БД)

## Архитектура и особенности

* **Слоистая архитектура:** Controller -> Service -> Repository.
* **Работа с БД:** Использование чистого JDBC без ORM. Все запросы параметризованы (защита от SQL-инъекций). Массовые операции реализованы через батчи (`batchUpdate`).
* **Безопасность:** 
  * Stateless-аутентификация на основе JWT (Access + Refresh).
  * Кастомный `JwtFilter` для проверки токенов.
  * Гибкая ролевая модель (`USER`, `EDITOR`, `ADMIN`) с использованием `@PreAuthorize` (Method Security).
* **Валидация:** Валидация входящих DTO через Jakarta Bean Validation (`@Valid`).
* **Обработка ошибок:** Централизованный `GlobalExceptionHandler` (`@RestControllerAdvice`), возвращающий унифицированный JSON-ответ при ошибках (400, 401, 403, 404, 500).
* **Миграции:** Управление схемой БД через Flyway (с поддержкой `baseline-on-migrate` для существующих баз).

## Структура проекта

```text
src/main/java/com/noname/forum/
├── controller/      # REST-контроллеры
├── domain/          # Сущности (Entity)
├── dto/             # Data Transfer Objects (Request/Response)
├── exception/       # Кастомные исключения и GlobalExceptionHandler
├── repository/      # Работа с БД (JDBC)
├── security/        # Конфигурация безопасности, JwtFilter, JwtProvider
└── service/         # Бизнес-логика
```

## Запуск проекта

### 1. Требования
* Установленный Docker (для запуска БД и тестов).
* JDK 21.
* Maven 3.9+.

### 2. Настройка переменных окружения
Создайте файл `.env` в корне проекта:

```env
DB_PASSWORD=your_db_password
JWT_SECRET_ACCESS=your_long_access_secret_min_32_chars
JWT_SECRET_REFRESH=your_long_refresh_secret_min_32_chars
```

### 3. Запуск базы данных (Docker)
```bash
docker run --name forum-db -e POSTGRES_PASSWORD=your_db_password -e POSTGRES_DB=forum -p 5432:5432 -d postgres:15
```

### 4. Сборка и запуск
```bash
mvn clean install
mvn spring-boot:run
```
Приложение будет доступно по адресу: `http://localhost:8080`

## Тестирование

Проект покрыт двумя видами тестов:

1. **Unit-тесты (`*Test`):** Проверяют бизнес-логику сервисов (Mockito) и валидацию DTO.
2. **Интеграционные тесты (`*IT`):** Поднимают полный контекст Spring и **реальную БД в Docker** через **Testcontainers**. Проверяют сквозные сценарии (HTTP -> Security -> Controller -> Service -> DB).

Для запуска **только юнит-тестов**:
```bash
mvn test
```

Для запуска **всех тестов (включая интеграционные с Docker)**:
```bash
mvn verify
```

## Документация API

После запуска приложения документация Swagger доступна по ссылке:
* **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
* **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## Роли и доступ

| Роль | Права |
| :--- | :--- |
| `USER` | Просмотр постов, создание своих постов, редактирование своего профиля. |
| `EDITOR` | Всё, что `USER`, плюс модерация постов (approve/reject). |
| `ADMIN` | Полный доступ, управление пользователями и ролями (`/admin/**`). |

## Планы по развитию
* [ ] Реалтзовать комментарии.
* [ ] Реализовать статусы постов.
* [ ] Микросервис уведомлений (обновление статуса поста / подтверждение почты).


---
*Разработано как пет-проект для демонстрации навыков backend-разработки на Java.*
