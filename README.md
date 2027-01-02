# Bug Tracker API

![tests](https://github.com/nfranza/bugtracker/actions/workflows/tests.yml/badge.svg)

A small REST API for tracking bugs, built to practise API test automation.

**Stack:** Java 21, Spring Boot, Spring Data JPA, H2, JUnit 5, REST Assured, GitHub Actions

## Endpoints

| Method | Path | What it does |
|---|---|---|
| POST | `/bugs` | Create a bug (title required) |
| GET | `/bugs` | List all bugs |
| GET | `/bugs/{id}` | Get one bug |
| PATCH | `/bugs/{id}/status?value=IN_PROGRESS` | Change status |

Status flow: `OPEN` → `IN_PROGRESS` → `CLOSED` → `OPEN` (reopen)

## What is tested

- A blank title is rejected (400)
- An unknown bug returns 404
- An open bug can be started (200)
- An open bug cannot be closed directly (409)
- Severity must be LOW, MEDIUM or HIGH; missing or invalid values are rejected (400)
- A closed bug can be reopened (200) but cannot go straight back to `IN_PROGRESS` (409)
- A garbage status value is rejected (409)
- Changing the status of an unknown bug returns 404
- A bug in progress cannot go back to `OPEN` (409)

## Run it

From the `bugtracker` folder (on Windows use `.\mvnw.cmd`):

```
./mvnw spring-boot:run
./mvnw verify
```

## UI (in progress)

A small Angular page that lists bugs. With the API running:

```
cd bugtracker-ui
npm install
ng serve --proxy-config proxy.conf.json
```