# JSON Mock Data Generator

Full-stack застосунок для аналізу клієнтського JSON і генерації нових mock-даних зі збереженням структури, типів, форматів і доменної логіки.

## Архітектура

```text
React + TypeScript UI
        │ REST
        ▼
Spring Boot Controller
        │
        ├─ validateJson → extractSchema → describeFields → buildPrompt
        │
        └─ generateMockJson → validateGeneratedJson → local fallback
                              │
                              └─ exact structure comparison
```

Backend не використовує базу даних і не логує вхідний JSON. Базовий аналіз та mock-генерація працюють локально без API-ключа. Якщо ввімкнути Spring AI, OpenAI поглиблює бізнес-описи та генерацію; будь-яка невалідна AI-відповідь автоматично замінюється локально згенерованим і структурно перевіреним JSON.

## Структура проєкту

```text
json-mock-generator/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/example/jsonmock/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── exception/
│       │   ├── pipeline/
│       │   ├── prompt/
│       │   ├── service/
│       │   └── util/
│       └── test/java/com/example/jsonmock/
├── frontend/
│   ├── package.json
│   └── src/
│       ├── api/
│       ├── components/
│       ├── types/
│       ├── App.tsx
│       └── index.css
└── examples/
```

## Вимоги

- Java 21
- Maven 3.9+
- Node.js 20.19+ або 22.12+
- npm 10+

## Запуск backend

Локальний режим без зовнішнього AI є стандартним:

```bash
cd backend
mvn spring-boot:run
```

API буде доступне на `http://localhost:8080`.

Щоб увімкнути OpenAI через Spring AI:

```bash
export SPRING_AI_MODEL_CHAT=openai
export OPENAI_API_KEY=your_key
export OPENAI_MODEL=gpt-4o-mini
mvn spring-boot:run
```

Скопіюйте [backend/.env.example](backend/.env.example) як пам’ятку для змінних. Spring Boot сам не завантажує `.env`; експортуйте значення у shell або налаштуйте їх у IDE.

## Запуск frontend

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Відкрийте `http://localhost:5173`. `VITE_API_BASE_URL` задає адресу backend і за замовчуванням дорівнює `http://localhost:8080`.

## Перевірка

Backend:

```bash
cd backend
mvn test
```

Frontend:

```bash
cd frontend
npm run lint
npm run build
```

## API через curl

Аналіз:

```bash
curl -X POST http://localhost:8080/api/json/analyze \
  -H 'Content-Type: application/json' \
  -d '{"jsonInput":"{\"customer\":{\"email\":\"person@example.com\",\"active\":true}}"}'
```

Генерація:

```bash
curl -X POST http://localhost:8080/api/json/generate-mock \
  -H 'Content-Type: application/json' \
  -d '{"sourceJson":"{\"id\":42,\"email\":\"person@example.com\"}","generationPrompt":"Preserve structure and generate realistic values"}'
```

Готові приклади:

- [вхідний JSON](examples/customer-order.json)
- [відповідь аналізу](examples/analyze-response.json)
- [mock JSON](examples/mock-customer-order.json)

## Конфігурація

| Змінна | Default | Призначення |
|---|---|---|
| `SPRING_AI_MODEL_CHAT` | `none` | `openai` вмикає Spring AI; `none` залишає повністю локальний режим |
| `OPENAI_API_KEY` | порожньо | API-ключ, потрібен лише для AI-режиму |
| `OPENAI_MODEL` | `gpt-4o-mini` | модель OpenAI |
| `SERVER_PORT` | `8080` | порт backend |
| `APP_LOG_LEVEL` | `INFO` | рівень логів для `com.example.jsonmock` |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | дозволені origins через кому |
| `VITE_API_BASE_URL` | `http://localhost:8080` | URL backend для frontend |

## Безпека та приватність

- Максимальний розмір JSON — 1 MB (перевіряється за UTF-8 байтами).
- Вхідний і згенерований JSON не зберігаються.
- Повний JSON не потрапляє в application logs.
- Кожен API-запит має `X-Request-ID`, який повертається у response header і додається до всіх пов'язаних логів.
- Локальний режим не передає дані зовнішнім AI-провайдерам.
- У режимі OpenAI початковий JSON передається API-провайдеру під час генерації. Не використовуйте реальні секрети або персональні дані без відповідної правової та безпекової оцінки.

## Поточні обмеження

- Для масиву структура полів виводиться за першим елементом; валідатор усе одно перевіряє кожен елемент і довжину.
- Локальний генератор використовує евристики назв полів і форматів, тому вузькоспеціалізована бізнес-семантика найкраще працює з увімкненим AI.
- `null` зберігається як `null`, бо без схеми неможливо надійно встановити його тип.
- Історія не зберігається навмисно.

## Подальший розвиток

- Додати авторизацію через Spring Security/OIDC.
- Зберігати зашифровану історію генерацій з політикою retention і явною згодою.
- Винести AI у provider-інтерфейс для OpenAI, Anthropic, Gemini та інших моделей.
- Додати локальну LLM через Ollama/OpenAI-compatible base URL.
- Замінити послідовний service pipeline на LangGraph4j: кожен клас у `pipeline/` вже є окремим незалежним кроком, а `JsonPipelineState` — спільним state.
- Додати експорт опису та mock JSON у файл.
- Додати JSON Schema import/export та налаштовувані правила для полів.

## Технології

Java 21, Spring Boot 3.5, Spring Web, Bean Validation, Spring AI 1.1, Jackson, Maven, React 19, TypeScript, Vite та звичайний CSS.
