# HintForge 🔨

**AI-Powered LeetCode Hint Generator API**

HintForge is a Spring Boot REST API that uses AI (via OpenRouter) to generate **progressive hints** for LeetCode problems — without ever giving away the solution. It helps users improve their problem-solving skills by guiding them to think, not copy.

---

## 📋 Table of Contents

- [Project Overview](#project-overview)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [API Reference](#api-reference)
- [Sample Requests & Responses](#sample-requests--responses)
- [Environment Variables](#environment-variables)
- [Architecture Explained](#architecture-explained)
- [Running Tests](#running-tests)

---

## Project Overview

Users send a LeetCode problem statement. The API returns:

- ✅ **Progressive hints** (beginner → intermediate → optimization)
- ✅ **Topic detection** (Arrays, DP, Graphs, etc.)
- ✅ **Brute force direction** (without code)
- ✅ **Optimized approach clues**
- ✅ **Edge cases to consider**
- ✅ **Expected time complexity**
- ❌ **NEVER returns full code solutions**

---

## Tech Stack

| Technology         | Purpose                          |
|--------------------|----------------------------------|
| Java 17            | Programming language             |
| Spring Boot 3.2    | Application framework            |
| Spring Web         | REST API support                 |
| Spring Validation  | DTO input validation             |
| Lombok             | Boilerplate reduction            |
| Jackson            | JSON serialization               |
| RestTemplate       | HTTP client for OpenRouter API   |
| OpenRouter API     | AI backend (GPT-3.5-turbo)       |
| JUnit 5 + Mockito  | Testing                          |
| Maven              | Build tool                       |

---

## Project Structure

```
HintForge/
├── src/
│   ├── main/
│   │   ├── java/com/hintforge/
│   │   │   ├── HintForgeApplication.java       ← App entry point
│   │   │   ├── controller/
│   │   │   │   └── HintController.java         ← REST endpoints
│   │   │   ├── service/
│   │   │   │   └── HintService.java            ← Business logic
│   │   │   ├── client/
│   │   │   │   └── OpenRouterClient.java       ← OpenRouter HTTP calls
│   │   │   ├── dto/
│   │   │   │   ├── HintRequest.java            ← Input DTO
│   │   │   │   ├── HintResponse.java           ← Output DTO
│   │   │   │   ├── ErrorResponse.java          ← Error format DTO
│   │   │   │   ├── OpenRouterRequest.java      ← AI request body
│   │   │   │   └── OpenRouterResponse.java     ← AI response body
│   │   │   ├── config/
│   │   │   │   └── AppConfig.java              ← RestTemplate bean
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java ← Catches all errors
│   │   │   │   ├── OpenRouterApiException.java ← AI error type
│   │   │   │   └── HintParsingException.java   ← Parsing error type
│   │   │   └── util/
│   │   │       ├── PromptBuilder.java          ← Builds AI prompts
│   │   │       └── HintResponseParser.java     ← Parses AI responses
│   │   └── resources/
│   │       └── application.properties          ← App configuration
│   └── test/
│       └── java/com/hintforge/
│           ├── service/HintServiceTest.java     ← Service unit tests
│           └── util/HintResponseParserTest.java ← Parser unit tests
├── pom.xml                                     ← Maven dependencies
├── requests.http                               ← Sample API requests
└── README.md
```

---

## Setup Instructions

### Prerequisites

- Java 17+ installed
- Maven 3.8+ installed
- An OpenRouter API key ([Get one free at openrouter.ai](https://openrouter.ai))

### Step 1: Clone / Download the project

```bash
cd HintForge
```

### Step 2: Set your OpenRouter API key

**Option A: Environment variable (recommended)**

```bash
# Linux / macOS
export OPENROUTER_API_KEY=your_openrouter_api_key_here

# Windows Command Prompt
set OPENROUTER_API_KEY=your_openrouter_api_key_here

# Windows PowerShell
$env:OPENROUTER_API_KEY="your_openrouter_api_key_here"
```

**Option B: IntelliJ IDEA**

1. Run → Edit Configurations
2. Add environment variable: `OPENROUTER_API_KEY=your_key_here`

### Step 3: Build the project

```bash
mvn clean install
```

### Step 4: Run the application

```bash
mvn spring-boot:run
```

You should see:
```
======================================
  HintForge API is up and running!
  POST http://localhost:8080/api/hints/generate
======================================
```

### Step 5: Test the API

```bash
curl -X POST http://localhost:8080/api/hints/generate \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Two Sum",
    "difficulty": "Easy",
    "problemStatement": "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target."
  }'
```

---

## API Reference

### POST `/api/hints/generate`

Generates AI-powered hints for a LeetCode problem.

**Request Body:**

| Field              | Type   | Required | Description                          |
|--------------------|--------|----------|--------------------------------------|
| `title`            | String | ✅ Yes   | Problem title (e.g., "Two Sum")     |
| `difficulty`       | String | ✅ Yes   | Must be `Easy`, `Medium`, or `Hard` |
| `problemStatement` | String | ✅ Yes   | The full problem description         |

**Response Body:**

| Field                  | Type          | Description                                      |
|------------------------|---------------|--------------------------------------------------|
| `topic`                | String        | Detected DSA topic (e.g., "Arrays + HashMap")    |
| `hints`                | List<String>  | 3 progressive hints (beginner → optimization)    |
| `bruteForceApproach`   | String        | Direction for brute-force (no code)              |
| `optimizedApproachClue`| String        | Clue toward the optimal solution                 |
| `expectedTimeComplexity`| String       | Expected time complexity (e.g., "O(n)")          |
| `edgeCases`            | List<String>  | Edge cases to consider                           |

**HTTP Status Codes:**

| Code | Meaning                                           |
|------|---------------------------------------------------|
| 200  | Success — hints generated                         |
| 400  | Bad Request — validation failed                   |
| 422  | Unprocessable Entity — AI response parsing failed |
| 502  | Bad Gateway — OpenRouter API error                |
| 500  | Internal Server Error — unexpected error          |

---

### GET `/api/hints/health`

Simple health check endpoint.

**Response:** `200 OK` — `"HintForge API is running! 🚀"`

---

## Sample Requests & Responses

### Two Sum (Easy)

**Request:**
```json
{
  "title": "Two Sum",
  "difficulty": "Easy",
  "problemStatement": "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target."
}
```

**Response:**
```json
{
  "topic": "Arrays + HashMap",
  "hints": [
    "Think about what information you need to remember as you scan through the array.",
    "For each number, can you calculate what its 'partner' value would need to be?",
    "A HashMap allows you to check if a value exists in O(1) time — how could that help eliminate a nested loop?"
  ],
  "bruteForceApproach": "Consider checking every pair of elements in the array to see if they sum to the target. This would involve two nested loops.",
  "optimizedApproachClue": "Think about a data structure that lets you store values you've already seen and look them up instantly.",
  "expectedTimeComplexity": "O(n)",
  "edgeCases": [
    "Duplicate numbers in the array",
    "Negative integers",
    "Target is zero",
    "Array with exactly two elements"
  ]
}
```

### Validation Error Response

**Request with invalid difficulty:**
```json
{
  "title": "Two Sum",
  "difficulty": "SuperHard",
  "problemStatement": "..."
}
```

**Response (400 Bad Request):**
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Difficulty must be one of: Easy, Medium, Hard",
  "path": "/api/hints/generate",
  "timestamp": "2024-01-15T10:30:00"
}
```

---

## Environment Variables

| Variable              | Required | Description                        |
|-----------------------|----------|------------------------------------|
| `OPENROUTER_API_KEY`  | ✅ Yes   | Your OpenRouter API key            |

Get your free API key at: [https://openrouter.ai/keys](https://openrouter.ai/keys)

---

## Architecture Explained

```
HTTP Request
     ↓
[HintController]       ← Receives request, validates input, returns response
     ↓
[HintService]          ← Orchestrates the hint generation flow
     ↓          ↓
[PromptBuilder]    [OpenRouterClient]     ← Builds prompts | Calls OpenRouter API
                       ↓
               [OpenRouter API]           ← External AI service
                       ↓
              [HintResponseParser]        ← Parses JSON response from AI
                       ↓
              [HintResponse DTO]          ← Clean structured response
```

**Key Design Principles:**
- **Single Responsibility**: Each class does ONE job
- **Dependency Injection**: Spring wires everything together
- **DTO Pattern**: Separate classes for input/output data
- **Custom Exceptions**: Specific, meaningful error handling
- **Global Exception Handler**: Consistent JSON error format

---

## Running Tests

```bash
# Run all tests
mvn test

# Run with verbose output
mvn test -Dtest=HintResponseParserTest,HintServiceTest
```

---

## Getting Your OpenRouter API Key

1. Visit [https://openrouter.ai](https://openrouter.ai)
2. Sign up for a free account
3. Go to **Keys** section
4. Click **Create Key**
5. Copy the key and set it as `OPENROUTER_API_KEY` environment variable

> 💡 **Free models available on OpenRouter:** `openai/gpt-3.5-turbo`, `mistralai/mistral-7b-instruct`, `google/gemma-7b-it`

---

## Resume Highlights

This project demonstrates:
- ✅ Spring Boot REST API development
- ✅ External API integration (OpenRouter / OpenAI-compatible)
- ✅ Clean architecture (Controller → Service → Client)
- ✅ DTO pattern with Bean Validation
- ✅ Global exception handling
- ✅ Environment variable management
- ✅ Unit testing with JUnit 5 + Mockito
- ✅ Prompt engineering for AI-powered apps
- ✅ JSON parsing with Jackson

---

*Built with ❤️ using Spring Boot + OpenRouter AI*

---

## Swagger UI

After running the app, open your browser and visit:

```
http://localhost:8080/swagger-ui.html
```

You can:
- Browse all API endpoints
- Read request/response schemas
- Try the API directly from the browser (no Postman needed)
- See example requests and responses

Raw OpenAPI JSON spec is available at:
```
http://localhost:8080/api-docs
```

---

## Environment Variables Setup

### Step 1: Copy the example file
```bash
cp .env.example .env
```

### Step 2: Fill in your API key in `.env`
```
OPENROUTER_API_KEY=your_actual_key_here
```

### Step 3: Export before running

**Linux/macOS:**
```bash
export OPENROUTER_API_KEY=your_actual_key_here
mvn spring-boot:run
```

**Windows CMD:**
```cmd
set OPENROUTER_API_KEY=your_actual_key_here
mvn spring-boot:run
```

**IntelliJ IDEA:**
Run → Edit Configurations → Environment Variables → add `OPENROUTER_API_KEY=your_key`

> ⚠️ Never commit your `.env` file. It is already listed in `.gitignore`.
