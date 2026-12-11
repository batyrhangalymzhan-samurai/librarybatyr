# Library REST API

REST API «Библиотека» на Spring Boot 3 (Java 17, Spring Data JPA, PostgreSQL, Swagger UI).

## Требования
- Java 17+
- Maven
- PostgreSQL (создайте базу, например `library`)

## Переменные окружения
- `DB_URL` — например `jdbc:postgresql://localhost:5432/library`
- `DB_USERNAME` — пользователь БД
- `DB_PASSWORD` — пароль БД

Linux/macOS:
```
export DB_URL=jdbc:postgresql://localhost:5432/library
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
```

Windows (PowerShell):
```
$env:DB_URL="jdbc:postgresql://localhost:5432/library"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_password"
```

## Запуск
```
mvn spring-boot:run
```

## Тесты
```
mvn clean test
```

## Документация API
После запуска откройте http://localhost:8080/swagger-ui.html

## Основные endpoint-ы
- `/api/authors`, `/api/books`, `/api/readers`, `/api/loans`
- `POST /api/loans/{id}/return`, `GET /api/loans/overdue`
- `GET /api/books?page=0&size=10&sort=title,asc&title=...&authorId=...`
