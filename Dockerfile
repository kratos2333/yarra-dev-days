# Two-stage image for the optional prod profile. The course does not teach deployment.
FROM eclipse-temurin:27-jdk AS build
WORKDIR /build
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw --batch-mode --quiet dependency:go-offline
COPY src/main src/main
RUN ./mvnw --batch-mode --quiet -Dmaven.test.skip=true package \
	&& cp target/yarra-dev-days-*.jar application.jar \
	&& java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:27-jre
RUN groupadd --system --gid 10001 yarra \
	&& useradd --system --uid 10001 --gid yarra --no-create-home --shell /usr/sbin/nologin yarra
WORKDIR /app
COPY --from=build /build/extracted/dependencies/ ./
COPY --from=build /build/extracted/spring-boot-loader/ ./
COPY --from=build /build/extracted/snapshot-dependencies/ ./
COPY --from=build /build/extracted/application/ ./
USER yarra
ENV SPRING_PROFILES_ACTIVE=prod
ENV JAVA_OPTS="-Xmx512m -XX:+ExitOnOutOfMemoryError"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar application.jar"]
