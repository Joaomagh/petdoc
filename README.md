# PetDoc

[![CI](https://github.com/Joaomagh/petdoc/actions/workflows/ci.yml/badge.svg)](https://github.com/Joaomagh/petdoc/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-6db33f)
![Angular 22](https://img.shields.io/badge/Angular-22-dd0031)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-336791)

Digital vaccination records for dogs and cats: register pets and doses, see what is due, get reminders and download the record as a PDF.

**▶ [Live demo](https://petdoc.138-2-243-253.sslip.io)** · click *Testar sem cadastro* to get a throwaway account with sample data, deleted after 24 hours. The interface and the code are in Portuguese.

![Landing page, demo account, dashboard and pet history](docs/prints/fluxo.gif)

| Landing page | Dashboard |
|---|---|
| ![Landing page](docs/prints/landing.png) | ![Dashboard](docs/prints/dashboard.png) |

| Pet vaccine history | Mobile |
|---|---|
| ![Vaccine history](docs/prints/historico-pet.png) | <img src="docs/prints/dashboard-mobile.png" alt="Dashboard on mobile" width="260"> |

## Features

- Sign-up and sign-in with server-side sessions (Spring Security)
- Pets, doses and a catalog of core and non-core vaccines
- Up-to-date, due-soon and overdue boosters on a dashboard
- E-mail reminders 15, 7 and 1 day before and on the due date (sending is not enabled on the demo)
- Vaccination record as a PDF

## Engineering highlights

| Problem | Solution | Test |
|---|---|---|
| Recruiters should not have to sign up | Each visitor gets an isolated demo account that expires. | [DemoServiceTest](backend/src/test/java/com/petdoc/service/DemoServiceTest.java) |
| Abuse of the demo button | Caps on active accounts and on accounts per IP per hour. | [DemoRateLimiterTest](backend/src/test/java/com/petdoc/security/DemoRateLimiterTest.java) |
| Reminders at the right moment | A scheduled job picks the doses at each reminder window. | [LembreteServiceTest](backend/src/test/java/com/petdoc/service/LembreteServiceTest.java) |
| Printable record | HTML rendered to PDF. | [CarteiraDigitalServiceTest](backend/src/test/java/com/petdoc/service/CarteiraDigitalServiceTest.java) |
| Regressions across front and back | CI builds the Docker image and runs Playwright on desktop and mobile. | [e2e/tests](e2e/tests) |

## Stack

- **Backend:** Java 21, Spring Boot 3.3, Spring Security, Spring Data JPA, Flyway, PostgreSQL, Spring Mail, OpenHTMLtoPDF, JaCoCo
- **Frontend:** Angular 22 (standalone, signals, zoneless), Tailwind CSS 4, Vitest
- **Infrastructure:** Docker, Caddy, Oracle Cloud (ARM VM), GitHub Actions with automatic deploy after CI

In production the Angular build is packaged inside the Spring Boot jar, so the UI and the API share one origin.

## Run it locally

You need Java 21, Node 22+ and Docker.

```bash
cp .env.example .env
docker compose up -d                  # PostgreSQL on port 5434
cd backend && ./mvnw spring-boot:run  # API on http://localhost:8080
cd frontend && npm ci && npm start    # http://localhost:4200
```

## Tests

```bash
cd backend && ./mvnw verify
cd frontend && npx ng test --watch=false
cd e2e && npm ci && npx playwright install chromium && npx playwright test  # app running on :8080
```

Configuration and deploy notes (in Portuguese): [docs/DEPLOY.md](docs/DEPLOY.md).

## Credits

PetDoc started as a team project at [bmatox/petdoc-app](https://github.com/bmatox/petdoc-app), with a Vue.js frontend. This repository keeps the team's commit history and continues the project with a new Angular frontend and Oracle Cloud deploy, with the members' permission.

**Original team:** Bruno Matos ([@bmatox](https://github.com/bmatox)) and João Pedro Rego Magalhães ([@Joaomagh](https://github.com/Joaomagh)).

Pet images come from the original project. Icons: [Lucide](https://lucide.dev) (ISC license).

## License

[MIT](LICENSE), by Bruno Matos and João Pedro Rego Magalhães.
