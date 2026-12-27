<div align="center">

[![CI/CD](https://img.shields.io/github/actions/workflow/status/fafeichter/ReparierenStattWegwerfen-BackOffice/ci-cd.yml?branch=main&style=flat&logo=githubactions&logoColor=white&label=CI%2FCD)](https://github.com/fafeichter/ReparierenStattWegwerfen-BackOffice/actions/workflows/ci-cd.yml)
[![Qodana](https://img.shields.io/github/actions/workflow/status/fafeichter/ReparierenStattWegwerfen-BackOffice/qodana_code_quality.yml?branch=main&style=flat&logo=jetbrains&logoColor=white&label=Qodana)](https://github.com/fafeichter/ReparierenStattWegwerfen-BackOffice/actions/workflows/qodana_code_quality.yml)
[![Deployment](https://img.shields.io/github/deployments/fafeichter/ReparierenStattWegwerfen-BackOffice/production?style=flat&label=deployment)](https://github.com/fafeichter/ReparierenStattWegwerfen-BackOffice/deployments)
[![Release](https://img.shields.io/github/v/release/fafeichter/ReparierenStattWegwerfen-BackOffice?style=flat&logo=github)](https://github.com/fafeichter/ReparierenStattWegwerfen-BackOffice/releases)

[![Last Commit](https://img.shields.io/github/last-commit/fafeichter/ReparierenStattWegwerfen-BackOffice?style=flat)](https://github.com/fafeichter/ReparierenStattWegwerfen-BackOffice/commits)
[![Issues](https://img.shields.io/github/issues/fafeichter/ReparierenStattWegwerfen-BackOffice?style=flat)](https://github.com/fafeichter/ReparierenStattWegwerfen-BackOffice/issues)
[![PRs](https://img.shields.io/github/issues-pr/fafeichter/ReparierenStattWegwerfen-BackOffice?style=flat)](https://github.com/fafeichter/ReparierenStattWegwerfen-BackOffice/pulls)
![GitHub repo size](https://img.shields.io/github/repo-size/fafeichter/ReparierenStattWegwerfen-BackOffice)
[![License](https://img.shields.io/badge/license-Non--Commercial-orange?style=flat)](LICENSE.md)

![Java](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2Ffafeichter%2FReparierenStattWegwerfen-BackOffice%2Fmain%2Fgradle%2Flibs.versions.toml&query=%24.versions.java&style=flat&logo=openjdk&logoColor=white&label=Java&color=ED8B00)
![Spring Boot](https://img.shields.io/badge/dynamic/toml?url=https%3A%2F%2Fraw.githubusercontent.com%2Ffafeichter%2FReparierenStattWegwerfen-BackOffice%2Fmain%2Fgradle%2Flibs.versions.toml&query=%24.versions%5B%27spring-boot%27%5D&style=flat&logo=springboot&logoColor=white&label=Spring%20Boot&color=6DB33F)
![Angular](https://img.shields.io/github/package-json/dependency-version/fafeichter/ReparierenStattWegwerfen-BackOffice/@angular/core?filename=frontend/package.json&style=flat&logo=angular&logoColor=white&label=Angular&color=DD0031)
![TypeScript](https://img.shields.io/github/package-json/dependency-version/fafeichter/ReparierenStattWegwerfen-BackOffice/dev/typescript?filename=frontend/package.json&style=flat&logo=typescript&logoColor=white&label=TypeScript&color=3178C6)
![Clarity](https://img.shields.io/github/package-json/dependency-version/fafeichter/ReparierenStattWegwerfen-BackOffice/@clr/angular?filename=frontend/package.json&style=flat&label=Clarity&color=0072A3)

[![Backend coverage](https://img.shields.io/endpoint?url=https%3A%2F%2Ffafeichter.github.io%2FReparierenStattWegwerfen-BackOffice%2Fbackend%2Fbadge.json&style=flat)](https://fafeichter.github.io/ReparierenStattWegwerfen-BackOffice/backend/)
[![Frontend coverage](https://img.shields.io/endpoint?url=https%3A%2F%2Ffafeichter.github.io%2FReparierenStattWegwerfen-BackOffice%2Ffrontend%2Fbadge.json&style=flat)](https://fafeichter.github.io/ReparierenStattWegwerfen-BackOffice/frontend/)

![Architecture](https://img.shields.io/badge/architecture-Modulith-blueviolet?style=flat)
![Design](https://img.shields.io/badge/design-DDD-blue?style=flat)

[Intro](#reparieren-statt-wegwerfen---backoffice) •
[Development Approach](#-development-approach) •
[Architecture & Design](#%EF%B8%8F-architecture--design) •
[Roadmap](#-roadmap) •
[Tech Stack](#%EF%B8%8F-tech-stack) •
[Development Setup](#%E2%80%8D%EF%B8%8F-development-setup) •
[Security](#-security) •
[License](#-license)

</div>

# Reparieren Statt Wegwerfen - Backoffice

This is the back-office application for my company,
[Reparieren Statt Wegwerfen](https://reparieren-statt-wegwerfen.at/), used to manage and track
my repair and refurbishment workflow. It replaces my legacy Apple Numbers-based solution,
which had reached the limits of its capabilities.

I decided to open-source this project to enforce better security practices, such as keeping
secrets out of the repository.

![Application Screenshot](docs/screencapture-dashboard.png)
*More screenshots of the UI can be found on the [releases page](https://github.com/fafeichter/ReparierenStattWegwerfen-BackOffice/releases).*

---

## 🚀 Development Approach

This project follows a pragmatic, iterative philosophy: **"Make it exist first, make it better later."**

- ⚡ **Deliver early:** Getting a working solution into daily use quickly comes first.
- 🔁 **Improve over time:** Real-world use guides how features are refined, refactored and extended.
- 🧹 **Keep the code healthy:** Improvements happen continuously, while the architecture and DDD principles described below are followed throughout.

---

## 🏗️ Architecture & Design

The application is built adhering to modern architectural practices to ensure maintainability,
scalability, and clean boundaries:

- **Modular Monolith (Modulith):** Promotes a highly structured monolithic architecture with
  strictly enforced package boundaries, combining the simplicity of a single deployment with the
  decoupled nature of microservices.
- **Domain-Driven Design (DDD):** Core business logic is modeled after my real-world
  refurbishment and repair workflows.

The following domains have been identified:

| Domain               | Module Name       | Description                                                                                                                                                                  | Root aggregates                                                           |
|:---------------------|:------------------|:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:--------------------------------------------------------------------------|
| **Device**           | `device`          | Tracks the entire lifecycle of a specific MacBook or iPad within the company — from initial acquisition through repair stages to resale, or its disassembly for spare parts. | `Device`, `DeviceNote`, `DeviceInstalledSparePart`, `DeviceTagAssignment` |
| **Business Partner** | `businesspartner` | A person or a company I buy from or sell devices and/or spare parts to..                                                                                                     | `BusinessPartner` (owns `BusinessPartnerAddress`)                         |
| **Model**            | `model`           | Defines all models I repair or refurbish: MacBooks and iPads with Apple Silicon.                                                                                             | `Model`, `ModelFeature` (read-only)                                       |
| **Spare Part**       | `sparepart`       | Manages spare parts required for device repair and refurbishment, sourced from business partners or harvested from disassembled devices.                                     | `SparePart` (read-only)                                                   |
| **Accounting**       | `accounting`      | Keeps track of balances, taxes, and invoices.                                                                                                                                | `AccountingInvoiceNumber`, `AccountingInvoice`                            |

Aggregate roots that change over time (device, device note, installed spare part, tag assignment, business partner) extend `AggregateRoot`, are created through factories, change their state through intention-revealing methods and record the domain events that are published after they have been saved. Catalogue data (models, model features, spare parts) and reference data (device statuses, grades, battery statuses, tags, countries, colors, storages, Apple silicons, ...) are read-only lookups without behavior and are cached.

### Patterns used

| Pattern                                     | Where                                                                                                             |
|:--------------------------------------------|:------------------------------------------------------------------------------------------------------------------|
| Modular Monolith (Spring Modulith)          | Modules with `allowedDependencies`, verified by tests and documented in `docs/spring-modulith`                    |
| Hexagonal architecture (ports and adapters) | `internal/{domain,application,infrastructure,interfaces}` in domain modules, enforced by `ArchitectureTests`      |
| Aggregate root, entity, value object        | Private state, intention-revealing methods, self-validation (`Device`, `BusinessPartner`, `Money`, `Actor`, ...)  |
| Typed identifiers                           | `DeviceId`, `BusinessPartnerId`, `ModelId` in the shared kernel for references between aggregates and module APIs |
| Repository (domain port)                    | `…Repository` interfaces in the domain, implemented by `…RepositoryAdapter` on top of `SpringData…Repository`     |
| Domain events                               | Aggregates record events (`AggregateRoot`); services save and then publish them via `DomainEventPublisher`        |
| Transactional outbox                        | Spring Modulith event publication registry (`event_publication`), failed events retried by `FailedEventRetryJob`  |
| Application service / use case              | `…UseCase` interface plus `…Service` per feature in `application/<feature>/`                                      |
| Read model / projection                     | `…Details` and `…Summary` classes returned by use cases, activity projections                                     |
| Factory method                              | Static factories on aggregates and value objects (`Device.create`, `DeviceNote.add`, `Actor.of`, ...)             |
| Builder                                     | Lombok `@Builder` for commands, read models and reconstitution of aggregates                                      |
| DTO / mapper                                | `…Request` and `…Response` in `interfaces/dtos`, MapStruct mappers between layers                                 |
| Published language                          | Module APIs `…Api` and shared types (`NamedIdRef`, `PageQuery`, `PageResult`) in the shared kernel                |
| Observer / publish-subscribe                | `@ApplicationModuleListener` and WebSocket publishers that push events to the Angular app                         |
| Cache-aside (reference data)                | `@Cacheable` on read-only reference data that never changes at runtime                                            |
| Strategy                                    | `LlmProvider` with `OpenAiLlmProvider` and `GeminiLlmProvider`, selected by the `PromptEngine`                    |
| Aspect-oriented logging                     | `SlowQueryWarningAspect`, `DatabaseMetricsLoggingAspect` and `SlowPromptWarningAspect`                            |

![Application Modules](docs/spring-modulith/modules.svg)
![CodeFlow](docs/codeflow/codeflow-card.svg)

---

## 📌 Roadmap

| Milestone | Name                  | Target            | Status      |
|-----------|-----------------------|-------------------|-------------|
| 1         | Excel Ablöse          | Autumn 2026       | Done ✅     |
| 2         | Make Backoffice Great | Q4 2026 / Q1 2027 | In progress |
| 3         | Accounting Domain     | 2027              | -           |
| 4         | Spare Parts Domain    | 2027              | -           |

### Milestone 1 – "Excel Ablöse"

**Target:** Autumn 2026

Replace the existing Apple Numbers spreadsheet with a modern web application built on Domain-Driven Design (DDD) principles.

### Milestone 2 – "Make Backoffice Great"

**Target:** Q4 2026 / Q1 2027

Improve the application based on experience from daily use, with a focus on UI/UX.

### Milestone 3 – "Accounting Domain"

**Target:** 2027

Implement the Accounting domain.

### Milestone 4 – "Spare Parts Domain"

**Target:** 2027

Implement the Spare Parts domain.

---

> **Note:** Every milestone includes ongoing work to keep the codebase healthy and stable, and strict adherence to DDD principles.

## 🛠️ Tech Stack

- **Backend:** Java / Spring Boot
- **Frontend:** Angular + Clarity Design System
- **Database:** MySQL
- **Identity & Access Management:** Keycloak

---

## 👨‍💻️ Development Setup

To run the application, install Docker and execute the preconfigured Angular and Spring Boot run configurations
within IntelliJ IDEA.

### Environment Configuration

The AI features need API keys. Create a `secrets.env` file from its template and provide your keys:

```bash
cp secrets.env.example secrets.env
```

```.env
OPENAI_API_KEY=<your_api_key>
GEMINI_API_KEY=<your_api_key>
```

### Optional Dependencies

Generating the project module diagram shown above requires `Graphviz`. You can install it using Homebrew and
this projects `Brewfile`:

```bash
brew bundle
```

---

## 🔒 Security

Please do not report security vulnerabilities through public GitHub issues.
See the [`SECURITY.md`](.github/SECURITY.md) file for details on how to report them.

---

## 📄 License

This project is licensed under the terms of the open-source license included in the repository.
See the [`LICENSE.md`](LICENSE.md) file for details.