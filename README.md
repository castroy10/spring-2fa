# Spring 2FA

![Java CI with Maven](https://github.com/castroy10/spring-2fa/actions/workflows/maven.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.x-green)
![Redis](https://img.shields.io/badge/Redis-8.x-red)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue)
![License](https://img.shields.io/github/license/castroy10/spring-2fa)
![GitHub issues](https://img.shields.io/github/issues/castroy10/spring-2fa)
![GitHub stars](https://img.shields.io/github/stars/castroy10/spring-2fa?style=social)

[🇷🇺 Русский язык](README_RU.md)

**Spring 2FA** is a demonstration application implementing secure Two-Factor Authentication (2FA) using PIN codes. The project showcases security best practices with Spring Security, session management, and thread-safe interactions with Redis.

## Features

- **Two-Step Authentication**:
    - **Step 1**: Standard login/password -> grants temporary `ROLE_PREAUTH`.
    - **Step 2**: One-time PIN code entry -> elevates privileges to `ROLE_2FA_AUTH`.
- **Brute-force Protection**:
    - Strict limit on PIN entry attempts.
    - **Atomic Decrement** in Redis (Race Condition protection).
    - Temporary automatic user blocking after exhausted attempts.
- **Data Storage**:
    - All temporary codes and counters are stored in Redis.
    - Uses TTL (Time To Live) for auto-expiration of codes and blocks.
- **UI/UX**:
    - Clean interface using Thymeleaf + Bootstrap 5.
    - Validation and user notifications.

## Used Technologies

- Java 21
- Spring Boot 4+ (Spring Security, Spring Web, Spring Data Redis)
- Redis 8.4.0
- Thymeleaf
- Maven
- Docker

## Getting Started

### Using Docker (Recommended)

The easiest way to run the application is via Docker Compose. It automatically sets up Redis and the application.

1. **Clone the repository:**
   ```bash
   git clone https://github.com/castroy10/spring-2fa.git
   cd spring-2fa
   ```

2. **Run the project:**
   ```bash
   docker compose up --build -d
   ```

3. **Open the app:**
   Go to: `http://localhost:8080`

### Local Run (Manual)

If you prefer running via IDE or Maven locally:

1. **Prerequisites**:
    - JDK 21+
    - Installed and running Redis (default port `6379`)

2. **Run:**
   ```bash
   ./mvnw spring-boot:run
   ```

## Test Credentials

Users are stored In-Memory for demonstration purposes (see `SecurityConfig.java`):

| Username (Email) | Password | Role |
|------------------|----------|------|
| `user@example.ru` | `12345` | USER |
| `admin@example.ru` | `12345` | ADMIN |

## How to Test

1. Open `http://localhost:8080`.
2. Enter credentials for one of the test users.
3. You will be redirected to `/second` for PIN entry.
4. **Where to get the code?**
    - Since this is a demo, the app **logs the PIN to the console**.
    - Look for a log line like: `INFO ... SendPinService : Sending pin to user@example.ru with pin code 1234`
5. Enter the code. On success, you will access the protected main page.
6. **Block Test**: Try entering a wrong code 3 times. Your account will be blocked for 1 minute.

## Configuration (application.yml)

```yaml
pin:
  timeout: 1m      # TTL for codes and block duration
  max_attempt: 3   # Max attempts allowed
  length: 4        # PIN code length
```

## Architecture

### AuthService
Manages the user privilege elevation process. Decoupled from the web context, returns DTOs.

### RedisService
Encapsulates all Redis operations. Implements atomic logic for attempt checking (`setIfAbsent` + `decrement`) to prevent race conditions.

### SecurityConfig
Configures the filter chain. Allows access to `/second` only for users with `PREAUTH` role, and to `/` only for `2FA_AUTH`.
