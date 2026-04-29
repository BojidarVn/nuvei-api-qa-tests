# Nuvei API QA Tests

REST API automation project for GitHub repository creation via `POST /user/repos`, implemented with Java, RestAssured, TestNG, Maven, and Allure.

## Project Overview
- Covers positive and negative scenarios for GitHub repository creation
- Uses real API calls against `https://api.github.com`
- Keeps authentication, API client logic, test data, and cleanup responsibilities separated

## Tech Stack
- Java 21
- RestAssured
- TestNG
- Maven
- Allure

## Authentication

The tests require a GitHub Personal Access Token.

Supported token options:

- Classic personal access token:
  - `repo` scope for repository creation
  - permissions sufficient for repository deletion/cleanup

- Fine-grained personal access token:
  - Repository permissions that allow creating and deleting repositories for the authenticated user

Optional:
- `GITHUB_LIMITED_TOKEN` can be used to simulate insufficient permissions in negative tests

PowerShell example:

```powershell
$env:GITHUB_TOKEN="your_token"
$env:GITHUB_LIMITED_TOKEN="your_limited_scope_token"
```

## How To Run Tests

```bash
mvn clean test
```

## Allure Report

```bash
mvn allure:serve
```

## Test Coverage

Positive:
- create public repository
- create private repository

Negative:
- invalid token
- missing name
- duplicate repository
- insufficient permissions 403/404

## Design Decisions
- Shared `RequestSpecification` is created in `BaseTest`
- `RepositoryClient` wraps the repository API calls
- Test data is centralized in `RepositoryTestData`
- Dynamic repository names are used to avoid collisions
- Cleanup runs after each test through `@AfterMethod`
- Logging is configured to avoid exposing the `Authorization` header

## Known Limitations
- Tests hit the real GitHub API
- Execution requires valid tokens and network access
- GitHub may return `403` or `404` for permission-related scenarios
- If `GITHUB_LIMITED_TOKEN` is not provided, the insufficient-permissions scenario is skipped
- Authenticated scenarios are skipped when `GITHUB_TOKEN` is not provided

## Submission Notes
- Do not commit personal access tokens
- Tokens are expected only through environment variables
- Generated folders such as `target/`, `.allure/`, and IDE files should not be committed
