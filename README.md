# Authorization System

Учебное веб-приложение для регистрации, аутентификации и ролевого управления пользователями. Backend написан на Java 21 и Spring Boot, данные хранятся в PostgreSQL, а интерфейс реализован на HTML, CSS и Vanilla JavaScript.

## Возможности

- регистрация пользователей;
- вход по логину и паролю;
- JWT-аутентификация с access- и refresh-токенами;
- автоматическое обновление access-токена;
- роли `USER` и `ADMIN`;
- просмотр личного профиля;
- смена пароля с завершением текущего сеанса;
- удаление собственной учётной записи с подтверждением паролем;
- просмотр пользователей в панели администратора;
- повышение пользователя с `USER` до `ADMIN`;
- удаление пользователей с ролью `USER`;
- защита от перебора паролей;
- миграции базы данных через Flyway;
- хеширование паролей с BCrypt.

Даты создания и последнего изменения учётных записей в интерфейсе не отображаются.

## Технологии

- Java 21
- Spring Boot 3.3.0
- Spring Security 6
- Spring Data JPA / Hibernate
- JWT
- BCrypt
- PostgreSQL
- Flyway
- Maven
- HTML5, CSS3, Vanilla JavaScript

## Требования

Перед запуском установите:

- JDK 21;
- Maven 3.8 или новее;
- PostgreSQL 12 или новее.

Проверка:

```powershell
java -version
mvn -version
psql --version
```

Если `psql` не найден, базу можно создать через pgAdmin.

## Структура проекта

```text
auth-project-final/
├── pom.xml
├── README.md
├── QUICKSTART.md
└── src/
    └── main/
        ├── java/com/authapp/
        │   ├── AuthApplication.java
        │   ├── config/
        │   ├── controller/
        │   ├── dto/
        │   ├── entity/
        │   ├── exception/
        │   ├── filter/
        │   ├── repository/
        │   ├── security/
        │   └── service/
        └── resources/
            ├── application.properties
            ├── db/migration/
            └── static/
                ├── index.html
                ├── css/style.css
                └── js/main.js
```
Файл application.properties демонстрационный

## Настройка PostgreSQL

Подключитесь к PostgreSQL под администратором, обычно `postgres`, и выполните:

```sql
CREATE USER auth_user WITH PASSWORD 'ЗАМЕНИТЕ_НА_СВОЙ_ПАРОЛЬ';
CREATE DATABASE auth_db OWNER auth_user;
```

Если пользователь или база уже существуют, не создавайте их повторно. Чтобы изменить пароль существующего пользователя:

```sql
ALTER USER auth_user WITH PASSWORD 'НОВЫЙ_ПАРОЛЬ';
```

Чтобы назначить существующей базе владельца:

```sql
ALTER DATABASE auth_db OWNER TO auth_user;
```

Пароль в PostgreSQL и пароль приложения должны совпадать.

## Конфигурация

Основные параметры находятся в файле:

```text
src/main/resources/application.properties
```

Текущая конфигурация приложения рассчитана на следующие значения:

```properties
spring.application.name=auth-system
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/auth_db
spring.datasource.username=auth_user
spring.datasource.password=ВАШ_НА_ПАРОЛЬ_БД
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.flyway.locations=classpath:db/migration

app.jwt.secret=ВАШ_ДЛИННЫЙ_СЛУЧАЙНЫЙ_СЕКРЕТ
app.jwt.access-token-expiration-ms=600000
app.jwt.refresh-token-expiration-ms=604800000

app.login.max-attempts=5
app.login.block-duration-minutes=15
app.login.attempt-window-minutes=15
app.login.cleanup-interval-minutes=60
```

Параметры токенов:

- access token — 600 000 мс, то есть 10 минут;
- refresh token — 604 800 000 мс, то есть 7 дней.

Параметры защиты входа:

- максимум 5 неудачных попыток;
- окно подсчёта — 15 минут;
- блокировка — 15 минут;
- очистка устаревших записей — каждые 60 минут.


## Запуск

Перейдите в каталог проекта:

```powershell
cd "C:\Users\tdval\Desktop\authorization_system"
```

Запустите приложение:

```powershell
mvn spring-boot:run
```

Успешный запуск подтверждают строки:

```text
Tomcat started on port 8080 (http)
Started AuthApplication
```

После этого откройте:

```text
http://localhost:8080
```

Остановка приложения:

```text
Ctrl+C
```

## Работа с интерфейсом

### Регистрация

Логин должен содержать от 3 до 50 латинских букв. Цифры, пробелы и специальные символы в логине не допускаются.

Пароль должен:

- содержать от 8 до 72 символов;
- включать хотя бы одну заглавную латинскую букву;
- включать хотя бы одну цифру;
- не содержать пробелов.

Новая учётная запись получает роль `USER`.

### Личный кабинет

Авторизованный пользователь может:

- увидеть ID, логин и роль;
- сменить пароль;
- удалить собственную учётную запись.

После смены пароля необходимо войти повторно.

### Панель администратора

Пользователь с ролью `ADMIN` может:

- просматривать список пользователей;
- повысить пользователя с ролью `USER` до `ADMIN`;
- удалить пользователя с ролью `USER`.

Через интерфейс нельзя изменить роль или удалить другого администратора.

Имя демонстрационного администратора в интерфейсе — `Admin`. Его пароль задаётся отдельно и в клиентском коде не хранится. Если начальный администратор создаётся миграцией, используйте пароль, предусмотренный этой миграцией или локальной конфигурацией проекта.

## REST API

### Общедоступные маршруты

| Метод | Маршрут | Назначение |
|---|---|---|
| `GET` | `/api/auth/csrf` | Получение CSRF-cookie клиентом |
| `POST` | `/api/auth/register` | Регистрация |
| `POST` | `/api/auth/login` | Вход |
| `POST` | `/api/auth/refresh` | Обновление access-токена |
| `POST` | `/api/auth/logout` | Выход |

Регистрация:

```http
POST /api/auth/register
Content-Type: application/json

{
  "login": "Example",
  "password": "Password1",
  "confirmPassword": "Password1"
}
```

Вход:

```http
POST /api/auth/login
Content-Type: application/json

{
  "login": "Example",
  "password": "Password1"
}
```

Access-токен передаётся защищённым маршрутам так:

```http
Authorization: Bearer <accessToken>
```

Refresh-токен обслуживается браузером через cookie; frontend не сохраняет access-токен в `localStorage` или `sessionStorage`.

### Маршруты пользователя

| Метод | Маршрут | Назначение |
|---|---|---|
| `GET` | `/api/users/me` | Получить свой профиль |
| `PATCH` | `/api/users/me/password` | Сменить пароль |
| `DELETE` | `/api/users/me` | Удалить свою учётную запись |

Смена пароля:

```json
{
  "currentPassword": "OldPassword1",
  "newPassword": "NewPassword2",
  "confirmPassword": "NewPassword2"
}
```

Удаление своей учётной записи:

```json
{
  "currentPassword": "Password1"
}
```

### Маршруты администратора

| Метод | Маршрут | Назначение |
|---|---|---|
| `GET` | `/api/admin/users` | Получить список пользователей |
| `POST` | `/api/admin/users/{id}/promote` | Повысить `USER` до `ADMIN` |
| `DELETE` | `/api/admin/users/{id}` | Удалить пользователя с ролью `USER` |

## Безопасность

- пароли хешируются BCrypt с коэффициентом 12;
- приложение использует stateless-конфигурацию Spring Security;
- защищённые API-маршруты требуют JWT в заголовке `Authorization`;
- маршруты `/api/admin/**` доступны только роли `ADMIN`;
- маршруты `/api/users/**` доступны ролям `USER` и `ADMIN`;
- CSRF-проверка исключена для `/api/**`, поскольку API использует Bearer JWT;
- access-токен хранится только в памяти JavaScript и исчезает после перезагрузки страницы;
- refresh-токен используется для восстановления сессии через cookie;
- в приложении действует ограничение неудачных попыток входа.



