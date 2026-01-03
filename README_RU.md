# Spring 2FA

![Java CI with Maven](https://github.com/castroy10/spring-2fa/actions/workflows/maven.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-green)
![Redis](https://img.shields.io/badge/Redis-8.x-red)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue)
![License](https://img.shields.io/github/license/castroy10/spring-2fa)
![GitHub issues](https://img.shields.io/github/issues/castroy10/spring-2fa)
![GitHub stars](https://img.shields.io/github/stars/castroy10/spring-2fa?style=social)

[🇺🇸 English version](README.md)

**Spring 2FA** — это демонстрационное приложение, реализующее безопасную двухфакторную аутентификацию (2FA) с использованием PIN-кодов. Проект демонстрирует правильные подходы к безопасности в Spring Security, работу с сессиями и защищенное взаимодействие с Redis.

## Возможности

- **Двухэтапная аутентификация**:
    - **Этап 1**: Стандартный ввод логина и пароля -> присвоение временной роли `ROLE_PREAUTH`.
    - **Этап 2**: Ввод одноразового PIN-кода -> повышение привилегий до `ROLE_2FA_AUTH`.
- **Защита от Brute-force**:
    - Строгое ограничение количества попыток ввода PIN-кода.
    - **Атомарный декремент** попыток в Redis (защита от Race Condition).
    - Временная автоматическая блокировка пользователя после исчерпания попыток.
- **Хранение данных**:
    - Все временные коды и счетчики хранятся в Redis.
    - Используется TTL (Time To Live) для автоматического удаления просроченных кодов и снятия блокировок.
- **UI/UX**:
    - Простой интерфейс на Thymeleaf + Bootstrap 5.
    - Валидация и уведомления.

## Использованные технологии

- Java 21
- Spring Boot 4+ (Spring Security, Spring Web, Spring Data Redis)
- Redis 8.4.0
- Thymeleaf
- Maven
- Docker

## Установка и запуск

### Использование Docker (Рекомендуется)

Самый простой способ запустить приложение — использовать Docker Compose. Он автоматически поднимет Redis и приложение.

1. **Клонируйте репозиторий:**
   ```bash
   git clone https://github.com/castroy10/spring-2fa.git
   cd spring-2fa
   ```

2. **Запустите проект:**
   ```bash
   docker compose up --build -d
   ```

3. **Откройте приложение:**
   Перейдите по адресу: `http://localhost:8080`

### Локальный запуск (Вручную)

Если вы хотите запустить приложение через IDE или Maven локально:

1. **Требования**:
    - JDK 21+
    - Установленный и запущенный Redis (порт по умолчанию `6379`)

2. **Запуск:**
   ```bash
   ./mvnw spring-boot:run
   ```

## Тестовые учетные данные

Пользователи хранятся в памяти (In-Memory) для демонстрационных целей (см. `SecurityConfig.java`):

| Логин (Email) | Пароль | Роль |
|---------------|--------|------|
| `user@example.ru` | `12345` | USER |
| `admin@example.ru` | `12345` | ADMIN |

## Как тестировать

1. Откройте `http://localhost:8080`.
2. Введите логин и пароль одного из тестовых пользователей.
3. Вас перенаправит на страницу `/second` для ввода PIN-кода.
4. **Где взять код?**
    - Так как это демо, приложение **пишет PIN-код в логи консоли**.
    - Найдите в логах строку вида: `INFO ... SendPinService : Sending pin to user@example.ru with pin code 1234`
5. Введите код. При успехе вы попадете на защищенную главную страницу.
6. **Тест блокировки**: Попробуйте ввести неверный код 3 раза подряд. Ваш аккаунт будет заблокирован на 1 минуту.

## Конфигурация (application.yml)

```yaml
pin:
  timeout: 1m      # Время жизни кода и длительность блокировки
  max_attempt: 3   # Максимальное количество попыток ввода
  length: 4        # Длина генерируемого PIN-кода
```

## Архитектура

### AuthService
Управляет процессом повышения привилегий пользователя. Не зависит от веб-контекста, возвращает DTO.

### RedisService
Инкапсулирует всю работу с Redis. Реализует атомарную логику проверки попыток (`setIfAbsent` + `decrement`) для предотвращения состояния гонки.

### SecurityConfig
Настраивает цепочку фильтров. Разрешает доступ к `/second` только пользователям с ролью `PREAUTH`, а к `/` — только с `2FA_AUTH`.