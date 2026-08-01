FROM eclipse-temurin:21-jre-jammy

ARG APP_VERSION=development

ENV APP_VERSION="${APP_VERSION}"
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

RUN groupadd --system --gid 10001 appgroup \
    && useradd \
        --system \
        --uid 10001 \
        --gid appgroup \
        --home-dir /app \
        --shell /usr/sbin/nologin \
        appuser

WORKDIR /app

COPY target/java-cicd-app.jar app.jar

RUN chown appuser:appgroup /app/app.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
