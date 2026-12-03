# Deploying the demo (optional)

The course does not teach packaging. These notes are here so a public demo can be rebuilt later.

The image is a two-stage Temurin 27 build. It runs as a non-root user with `SPRING_PROFILES_ACTIVE=prod`.

The host must provide:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `PORT` if the process should listen somewhere other than 8080
- `OPENAI_API_KEY` only if Ask the Desk should answer

The prod profile turns off OpenTelemetry export and restores the JSON sample every night at 4:00 AM Australia/Melbourne, because the demo logins are shared.

`railway.json` points a host at the Dockerfile. It is not required to run the app locally.
