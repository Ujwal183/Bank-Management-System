FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --create-home --uid 10001 appuser
COPY --from=build /workspace/target/classroom-funds-2.0.0.jar /app/app.jar
COPY render-start.sh /app/render-start.sh
RUN chmod +x /app/render-start.sh && mkdir -p /app/uploads/receipts && chown -R appuser:appuser /app
USER appuser
EXPOSE 8080
ENTRYPOINT ["/app/render-start.sh"]
