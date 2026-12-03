# Yarra Dev Days

A server-rendered conference site for **Yarra Dev Days 2027**, a fictional Melbourne developer conference at Flinders Wharf Hall. The app is the lab for a Spring Boot 4 walkthrough: one real program, built up module by module, instead of a pile of unrelated snippets.

The cast, venue, sponsors, and the instructor intro below are invented for this repository. The technical path follows [Dan Vega's Spring Boot 4 Crash Course](https://www.youtube.com/watch?v=ABEEqNEGc7w). This is not an official fork, and it does not include that course's slides or photographs.

## 这是什么

这是一个用 Spring Boot 4 写的会议网站教学项目，会议叫 **Yarra Dev Days**（亚拉开发者日），地点是虚构的墨尔本 Flinders Wharf Hall。内容按课程模块排列：模块化 starter、Postgres、Flyway、Spring Data JDBC、Jackson 3、JTE、Spring Security 7、CFP 校验、测试、配置、JSpecify、HTTP 接口与重试、虚拟线程、API 版本、Spring AI、OpenTelemetry，以及 Spring Data AOT。

人物、会场和赞助商都是虚构的。灵感来自 Dan Vega 的 Spring Boot 4 Crash Course，但本仓库不是官方版本。

## Stack

| Piece | Version |
|---|---|
| JDK | 27 (course `.sdkmanrc` names `27.0.1.1-oracle`; this tree builds on Temurin `27.0.1.1+4`) |
| Maven | Wrapper 3.3.4, Maven 3.9.16 |
| Spring Boot | 4.2.0 |
| Spring AI | 2.0.2 |
| JTE | 3.2.4 |
| Error Prone / NullAway | 2.50.0 / 0.14.1 |
| Postgres | 18 |
| Grafana LGTM | `grafana/otel-lgtm:0.33.1` |
| OpenTelemetry Logback appender | 2.34.0-alpha |

Package: `dev.yarradevdays`. The app listens on **8090**.

## Run

You need JDK 27, Docker (for Postgres and Grafana), and an OpenAI key only if you want Ask the Desk to answer.

```sh
./mvnw -v
./mvnw spring-boot:run
```

Open <http://localhost:8090>. The first run starts Compose, applies Flyway, and loads the JSON seed. Grafana is at <http://localhost:3000> with no login.

```sh
./mvnw test
docker compose stop
docker compose down -v
./mvnw spring-boot:run -Dspring-boot.run.profiles=performance
./mvnw -Paot clean package
```

Tests start Postgres 18 with Testcontainers. `GitHubSyncTests` binds port **18181**.

## Demo logins

Password is the same as the username. Accounts are in memory.

| User | Password | Role |
|---|---|---|
| `nell` | `nell` | Organizer. Implies speaker and attendee. Lands on the dashboard. Linked to Mira Ellison (`mirae`). |
| `harperq` | `harperq` | Speaker. Harper Quinn. |
| `samira` | `samira` | Attendee. Opens the tickets page. There is no payment. |

The demo clock treats **2026-10-01** as today, so the call for papers (open until 15 August 2027, 23:59 Australia/Melbourne) stays open.

## The cast

Yarra Dev Days 2027 runs **16–18 November 2027** in Melbourne, time zone `Australia/Melbourne`. Tuesday is workshops. Wednesday opens with a co-taught keynote, *Two Currents*, by Harper Quinn and Mira Ellison. That keynote is why schedule API v1 (one speaker) and v2 (a list of speakers) both exist.

Rooms: Wharf Hall (1200), Lantern (400), Tramway (250).

Sponsors, all fictional: Paperbark Cloud, Merri Systems, Cobalt Tram, Nightjar Analytics, Saltpan Hosting, Wattleforge.

Avatars are generated initials, not photographs.

**Instructor for this lab:** Avery Lang, a fictional educator who teaches from a desk in Southbank. Avery is not a stand-in for the original course author. Credit for the curriculum shape belongs to Dan Vega's video, linked above.

## Modules

`main` is the finished app. If you checked out a module branch, the code is the snapshot for that lesson, not the finished app. Branches `03-start` / `03-end` through `17-start` / `17-end` are progressive snapshots. `03-end` and `04-start` are the same commit, and the same pairing continues through `17-start` (which is `16-end`). Diff a lesson with `git diff 07-start 07-end`. Modules 01, 02, and 18 have no branch. Notes for every module are in [`modules/`](modules/README.md).

Three ways code shows up, same idea as the course: short pieces you type to learn an API, larger features you review as a diff, and templates, CSS, and seed data that arrive finished.

| Module | Branch | What it teaches |
|---|---|---|
| 01 | — | One app, not snippets. What the site contains. |
| 02 | — | Boot 4 modular starters. `webmvc` replaces `web`. Flyway needs its own starter. `@MockitoBean` replaces `@MockBean`. |
| 03 | `03-start` / `03-end` | `GET /api/schedule` with hard-coded sessions. |
| 04 | `04-start` / `04-end` | Compose Postgres 18, Flyway, Spring Data JDBC. |
| 05 | `05-start` / `05-end` | JSON seed, Jackson 3 `JsonMapper`, schedule read from Postgres. |
| 06 | `06-start` / `06-end` | JTE pages, dev mode, precompiled templates in tests. |
| 07 | `07-start` / `07-end` | Security 7, custom login, role hierarchy, three roles. |
| 08 | `08-start` / `08-end` | CFP validation, organizer accept/reject, RFC 9457 problem details. |
| 09 | `09-start` / `09-end` | `MockMvcTester`, `RestTestClient`, Testcontainers. |
| 10 | `10-start` / `10-end` | `@ConfigurationProperties`, demo clock, lazy JDBC connections. |
| 11 | `11-start` / `11-end` | JSpecify `@NullMarked` and NullAway as a compile error. |
| 12 | `12-start` / `12-end` | HTTP interfaces, `@Retryable`, `@ConcurrencyLimit`, fake GitHub. |
| 13 | `13-start` / `13-end` | Virtual threads. One-at-a-time refresh versus a virtual thread per speaker. |
| 14 | `14-start` / `14-end` | Built-in API versioning, co-speakers, Deprecation and Sunset headers. |
| 15 | `15-start` / `15-end` | Spring AI bonus: Ask the Desk, tools, guard, quotas. |
| 16 | `16-start` / `16-end` | OpenTelemetry starter and Grafana LGTM. |
| 17 | `17-start` / `17-end` | Spring Data AOT on a regular JDK. No GraalVM. |
| 18 | — | Recap. Next steps: reviews, Actuator, packaging. Out of scope here. |

## API

```sh
curl -i http://localhost:8090/api/schedule
curl -i -H 'API-Version: 2' http://localhost:8090/api/schedule
curl -i http://localhost:8090/api/v2/schedule
curl -i http://localhost:8090/api/versions
```

Version 1 is deprecated from 12 August 2026 and has a sunset of 31 January 2027, Australia/Melbourne, which is `Sat, 30 Jan 2027 13:00:00 GMT`. HTML pages are not marked deprecated.

## License

[MIT](LICENSE). The original course repository had no license when this lab was written. Do not copy that repository's prose, slides, or photos into this one.
