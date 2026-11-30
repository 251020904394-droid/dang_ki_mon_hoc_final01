FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app/CourseReg
COPY --from=build /build/target/app.jar ./app.jar
COPY web ./web
COPY data ./data
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
