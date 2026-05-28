FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml ./
COPY mcp-server-common/pom.xml mcp-server-common/
COPY mcp-server-elasticsearch/pom.xml mcp-server-elasticsearch/
RUN mvn dependency:go-offline -B || true
COPY . .
RUN mvn clean package -pl mcp-server-elasticsearch -am -DskipTests -B

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S mcp && adduser -S mcp -G mcp
WORKDIR /app
COPY --from=build /app/mcp-server-elasticsearch/target/*.jar app.jar
USER mcp
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--spring.profiles.active=web"]
