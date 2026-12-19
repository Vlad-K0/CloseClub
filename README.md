## CloseClub

Бэкенд «закрытого клуба» на Spring Boot: учёт участников и доступ по QR-ключам.
У каждого участника один активный QR-ключ. При входе (check-in) ключ «сгорает»:
старый деактивируется и участнику выдаётся новый — ключ по сути одноразовый, поделиться им с кем-то нельзя.

### Стек

- Java 17, Spring Boot 4.2 (Web MVC, Data JPA, Validation)
- PostgreSQL, Lombok, Gradle (wrapper)

### API

| Метод | Путь | Что делает |
|---|---|---|
| `GET` | `/api/users` | Список всех пользователей с их ключами |
| `GET` | `/api/users/{id}` | Пользователь по id |
| `POST` | `/api/users` | Создать пользователя (+ первый QR-ключ) |
| `PUT` | `/api/users/{id}` | Переименовать пользователя |
| `DELETE` | `/api/users/{id}` | Удалить пользователя (ключи удаляются каскадом) |
| `GET` | `/api/users/{id}/keys` | Текущий активный QR-ключ |
| `POST` | `/api/users/{id}/keys` | Выдать новый QR-ключ (старый гасится) |
| `PUT` | `/api/users/keys/{uuid}` | Изменить `createdAt` ключа |
| `DELETE` | `/api/users/keys/{uuid}` | Удалить ключ |
| `POST` | `/api/users/check-in` | Вход по QR-ключу |

### Быстрый старт

1. Поднять PostgreSQL в Docker. Схема и тестовые данные — в [`src/main/resources/sql/database.sql`](src/main/resources/sql/database.sql) (таблицы `users`, `user_access_keys` + тестовые участники ЗАПУСКАТЬ ОДИН РАЗ схема только для теста).
2. Настройки подключения — в `src/main/resources/application.yml` (есть шаблон `application.yml.example`):

   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5433/postgres
       username: postgres
       password: "пароль"
   ```
   Порт БД пробрасываю 5433:5432, если у вас не так поправьте порт перед включением. 
3. Запуск:

   ```bash
   ./gradlew bootRun
   ```
   Приложение поднимется на `http://localhost:8080`.
