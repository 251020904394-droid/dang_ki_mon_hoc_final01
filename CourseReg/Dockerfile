FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY src ./src
COPY web ./web
COPY data ./data

RUN mkdir -p out \
    && javac --add-modules jdk.httpserver -encoding UTF-8 -d out $(find src -type f -name "*.java" ! -path "src/test/*")

ENV PORT=8080
EXPOSE 8080

CMD ["java", "--add-modules", "jdk.httpserver", "-cp", "out", "main.Main"]
