## Backend

### Технологический стек

- Java 21
- Spring Boot 3.5.16
- Spring Web
- Spring Security
- Spring JDBC
- Spring Data Redis
- Spring Session
- Spring Mail
- PostgreSQL 16
- Redis 7
- Flyway
- Maven
- Docker Compose
- JUnit 5
- Testcontainers

### Требования

- JDK 21
- Docker
- Docker Compose

Отдельная установка Maven не требуется.
В проекте используется Maven Wrapper.

### Локальный запуск

#### 1. Настройка переменных окружения

Создайте файл `.env` в корне проекта на основе `.env.example`.

Windows (PowerShell):

```powershell
Copy-Item .env.example .env
```

Linux / macOS:

```bash
cp .env.example .env
```

#### 2. Запуск инфраструктуры

Из корневой директории проекта выполните:

```bash
docker compose up -d
```

Проверить состояние контейнеров:

```bash
docker compose ps
```

#### 3. Запуск приложения

Перейдите в директорию бэкенда:

```bash
cd backend
```

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
./mvnw spring-boot:run
```

### Доступные сервисы

| Сервис | Адрес |
|---|---|
| Backend | http://localhost:8080 |
| Health Check | http://localhost:8080/actuator/health |
| Mailpit UI | http://localhost:8025 |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |
| SMTP | localhost:1025 |

### Тестирование

Для запуска тестов необходимо наличие работающего Docker.

Windows (PowerShell):

```powershell
.\mvnw.cmd clean verify
```

Linux / macOS:

```bash
./mvnw clean verify
```

Тестовые экземпляры PostgreSQL и Redis создаются
автоматически с помощью Testcontainers.

### Проверки бэкенда

GitHub Actions запускает `backend-verify` для PR в `develop` и `main`
и при обновлении этих веток. Локально используйте команду `clean verify`
из раздела «Тестирование» в каталоге `backend`. Testcontainers запускает
PostgreSQL и Redis самостоятельно. Docker Compose для этих тестов не требуется.

JaCoCo проверяет покрытие строк отдельно для двух групп классов.
Порог для каждой группы составляет 60%.

- Сервисы из пакетов `service` и их подпакетов.
- CSV-парсер из пакета `importing.parser` и его подпакетов.

Пока в группе нет исполняемых строк, её порог не влияет на результат.
Общий отчёт включает и классы за пределами этих групп.
Локальный отчёт открывается в `backend/target/site/jacoco/index.html`.
В GitHub Actions отчёты доступны в архиве `backend-reports` в течение 7 дней.

### Остановка инфраструктуры

Из корневой директории проекта выполните:

```bash
docker compose down
```

Данные PostgreSQL сохраняются в именованном Docker volume.

## Правила разработки

Правила работы с ветками, коммитами и Pull Request
описаны в [CONTRIBUTING.md](CONTRIBUTING.md).