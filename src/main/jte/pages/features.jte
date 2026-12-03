@template.layout.page(title = "How this app is built", content = @`
<main class="wrap narrow">
    <h1>How this app is built</h1>
    <p class="lede">Yarra Dev Days is a server-rendered conference site used to walk through Spring Boot 4. The cast is fictional. The framework is not.</p>
    <h2>Modular starters</h2>
    <p>Boot 4 configures what you ask for. This app uses <code>webmvc</code>, <code>data-jdbc</code>, <code>flyway</code>, <code>validation</code>, <code>security</code>, <code>restclient</code>, and <code>opentelemetry</code>, each with a matching test starter. <code>@MockitoBean</code> replaces <code>@MockBean</code>.</p>
    <h2>Postgres, Flyway, JDBC</h2>
    <p>Docker Compose starts Postgres 18. Flyway owns the schema, including co-speakers. Repositories are Spring Data JDBC, not JPA. A <code>JdbcPostgresDialect</code> bean lets Spring Data AOT generate repository code without a live connection.</p>
    <h2>Jackson 3</h2>
    <p>The sample file is read with Boot's <code>JsonMapper</code> from <code>tools.jackson</code>. Dates are ISO-8601. The loader runs only when the database is empty.</p>
    <h2>JTE</h2>
    <p>Pages are typed Java templates. Development mode recompiles them. Tests and production use the templates the Maven plugin compiled.</p>
    <h2>Security</h2>
    <p>Spring Security 7. The public site is open. Speakers, attendees, and organizers have roles, and organizer implies the other two. The login page is ours. Passwords are the usernames, on purpose.</p>
    <h2>Call for papers</h2>
    <p>Bean Validation requires a real description: at least 280 characters. Organizers accept or reject from the dashboard. Bad API requests come back as RFC 9457 problem details.</p>
    <h2>HTTP interfaces and retries</h2>
    <p><code>@ImportHttpServices</code> builds a GitHub client from <code>spring.http.serviceclient.github</code>. The base URL points at <code>/fake-github</code> inside this app. <code>@Retryable</code> and <code>@ConcurrencyLimit</code> live in Framework 7.</p>
    <h2>Virtual threads</h2>
    <p><code>spring.threads.virtual.enabled</code> runs each request on a virtual thread. Refreshing profiles still has to fan out inside the request. The dashboard has both buttons so you can see the difference.</p>
    <h2>API versions</h2>
    <p>Version 1 has one speaker. Version 2 has a list, because the opening keynote is co-taught. Ask with <code>/api/v2/schedule</code> or <code>API-Version: 2</code>. Version 1 sends Deprecation, Sunset, and Link headers. HTML pages do not.</p>
    <h2>Ask the Desk</h2>
    <p>Optional Spring AI chat. Without <code>OPENAI_API_KEY</code> the widget says it is not set up. Tools read the real schedule. A word-check guard and quotas (5 per visitor per hour, 50 per day) sit in front of the model.</p>
    <h2>Observability</h2>
    <p><code>spring-boot-starter-opentelemetry</code> plus the Grafana LGTM container. Sampling is 100% in this demo. Security observations are off so they do not hide the app spans. A Logback appender forwards logs with trace ids.</p>
</main>
`)
