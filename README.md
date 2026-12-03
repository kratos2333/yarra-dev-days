# Yarra Dev Days

这是 **Yarra Dev Days 2027** 的服务端渲染会议网站。会议是虚构的，地点在墨尔本的 Flinders Wharf Hall。整个应用是一套 Spring Boot 4 实验：用一个真实项目，按模块一点点搭起来，而不是一堆互不相关的片段。

下面的人物、会场、赞助商和讲师介绍都是为本仓库新写的。技术路线跟着 [Dan Vega 的 Spring Boot 4 Crash Course](https://www.youtube.com/watch?v=ABEEqNEGc7w)。这不是官方复刻，也不包含那门课的幻灯片或照片。

## 这是什么

用 Spring Boot 4 写的会议网站教学项目。知识点按模块排开：模块化 starter、Postgres、Flyway、Spring Data JDBC、Jackson 3、JTE、Spring Security 7、CFP 校验、测试、配置、JSpecify、HTTP 接口与重试、虚拟线程、API 版本、Spring AI、OpenTelemetry，以及 Spring Data AOT。

人物、会场和赞助商都是虚构的。灵感来自 Dan Vega 的 Spring Boot 4 Crash Course，本仓库不是官方版本。

## 技术栈

| 组件 | 版本 |
|---|---|
| JDK | 27（课程的 `.sdkmanrc` 写的是 `27.0.1.1-oracle`；这棵树用 Temurin `27.0.1.1+4` 构建） |
| Maven | Wrapper 3.3.4，Maven 3.9.16 |
| Spring Boot | 4.2.0 |
| Spring AI | 2.0.2 |
| JTE | 3.2.4 |
| Error Prone / NullAway | 2.50.0 / 0.14.1 |
| Postgres | 18 |
| Grafana LGTM | `grafana/otel-lgtm:0.33.1` |
| OpenTelemetry Logback appender | 2.34.0-alpha |

包名是 `dev.yarradevdays`。应用监听 **8090**。

## 运行

需要 JDK 27 和 Docker（用来起 Postgres 和 Grafana）。只有当你希望 Ask the Desk 真正回答时，才需要 OpenAI 的密钥。

```sh
./mvnw -v
./mvnw spring-boot:run
```

打开 <http://localhost:8090>。第一次运行会启动 Compose、执行 Flyway，并装入 JSON 示例数据。Grafana 在 <http://localhost:3000>，不用登录。

```sh
./mvnw test
docker compose stop
docker compose down -v
./mvnw spring-boot:run -Dspring-boot.run.profiles=performance
./mvnw -Paot clean package
```

测试用 Testcontainers 自己起 Postgres 18。`GitHubSyncTests` 占用端口 **18181**。

## 演示账号

密码和用户名相同。账号只存在内存里。

| 用户 | 密码 | 角色 |
|---|---|---|
| `nell` | `nell` | 组织者。同时具备讲者和观众的权限。登录后进入仪表盘。对应讲者 Mira Ellison（`mirae`）。 |
| `harperq` | `harperq` | 讲者。Harper Quinn。 |
| `samira` | `samira` | 观众。可以打开票务页。没有付款。 |

演示时钟把 **2026-10-01** 当作今天，所以征稿（开放到 2027 年 8 月 15 日 23:59，Australia/Melbourne）会一直开着。

## 人物与会场

Yarra Dev Days 2027 于 **2027 年 11 月 16 日至 18 日** 在墨尔本举行，时区是 `Australia/Melbourne`。周二是工作坊。周三的开场主题演讲 *Two Currents* 由 Harper Quinn 和 Mira Ellison 合讲。正因为这场演讲有两位讲者，日程 API 才同时有 v1（一位讲者）和 v2（讲者列表）。

会场房间：Wharf Hall（1200 座）、Lantern（400 座）、Tramway（250 座）。

赞助商都是虚构的：Paperbark Cloud、Merri Systems、Cobalt Tram、Nightjar Analytics、Saltpan Hosting、Wattleforge。

头像是生成的姓名首字母，不是照片。

**本实验的讲师：** Avery Lang，一位虚构的教师，在 Southbank 的一张桌子前讲这门课。Avery 不是原课程作者的替身。课程结构的出处是上面链接里 Dan Vega 的视频。

## 模块

`main` 是做完的应用。如果你检出的是某个模块分支，那份代码只是那一课的快照，不是最终成品。`03-start` / `03-end` 一直到 `17-start` / `17-end` 是按课推进的快照。`03-end` 和 `04-start` 是同一次提交，后面也是这样配对，直到 `17-start`（它就是 `16-end`）。对比一课的前后，用 `git diff 07-start 07-end`。模块 01、02、18 没有分支。每一课的笔记在 [`modules/`](modules/README.md)。

代码落到屏幕上有三种方式，和原课程一样：短的几行你自己敲，用来记住一个新 API；大一点的功能先看 diff；模板、CSS 和示例数据是做好了直接放进来的。

| 模块 | 分支 | 这一课在讲什么 |
|---|---|---|
| 01 | — | 做一个完整应用，而不是片段。这个网站里有什么。 |
| 02 | — | Boot 4 的模块化 starter。`webmvc` 取代 `web`。Flyway 要单独的 starter。`@MockitoBean` 取代 `@MockBean`。 |
| 03 | `03-start` / `03-end` | 硬编码的 `GET /api/schedule`。 |
| 04 | `04-start` / `04-end` | Compose 里的 Postgres 18、Flyway、Spring Data JDBC。 |
| 05 | `05-start` / `05-end` | JSON 示例数据、Jackson 3 的 `JsonMapper`，日程从 Postgres 读出。 |
| 06 | `06-start` / `06-end` | JTE 页面、开发模式，测试里用预编译模板。 |
| 07 | `07-start` / `07-end` | Security 7、自定义登录页、角色层级、三种角色。 |
| 08 | `08-start` / `08-end` | CFP 校验、组织者接受或拒绝、RFC 9457 problem details。 |
| 09 | `09-start` / `09-end` | `MockMvcTester`、`RestTestClient`、Testcontainers。 |
| 10 | `10-start` / `10-end` | `@ConfigurationProperties`、演示时钟、惰性 JDBC 连接。 |
| 11 | `11-start` / `11-end` | JSpecify 的 `@NullMarked`，NullAway 把空值问题变成编译错误。 |
| 12 | `12-start` / `12-end` | HTTP 接口、`@Retryable`、`@ConcurrencyLimit`、假的 GitHub。 |
| 13 | `13-start` / `13-end` | 虚拟线程。逐个刷新，以及每个讲者一条虚拟线程。 |
| 14 | `14-start` / `14-end` | 内置 API 版本、联合讲者、Deprecation 和 Sunset 头。 |
| 15 | `15-start` / `15-end` | Spring AI 加餐：Ask the Desk、工具、话题守卫、配额。 |
| 16 | `16-start` / `16-end` | OpenTelemetry starter 和 Grafana LGTM。 |
| 17 | `17-start` / `17-end` | 在普通 JDK 上做 Spring Data AOT。不需要 GraalVM。 |
| 18 | — | 收束。接下来可以做评审、Actuator、打包。本课不讲这些。 |

## API

```sh
curl -i http://localhost:8090/api/schedule
curl -i -H 'API-Version: 2' http://localhost:8090/api/schedule
curl -i http://localhost:8090/api/v2/schedule
curl -i http://localhost:8090/api/versions
```

版本 1 从 2026 年 8 月 12 日起标记为弃用，日落时间是 2027 年 1 月 31 日 0 点（Australia/Melbourne），换算成 `Sat, 30 Jan 2027 13:00:00 GMT`。HTML 页面不会带上弃用头。

## 许可证

[MIT](LICENSE)。写这个实验时，原课程仓库没有许可证。不要把那个仓库的文字、幻灯片或照片抄进这里。
