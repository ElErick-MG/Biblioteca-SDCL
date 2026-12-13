FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY gradlew .
COPY gradle/wrapper/ gradle/wrapper/
COPY server/ server/

RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

RUN ./gradlew --no-daemon -p server installDist

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/server/build/install/bibliosec-server/ /app/

RUN groupadd --system bibliosec && \
    useradd --system --gid bibliosec bibliosec && \
    mkdir -p /app/data && \
    chown bibliosec:bibliosec /app/data && \
    chmod 750 /app/data

USER bibliosec

EXPOSE 8080

ENTRYPOINT ["/app/bin/bibliosec-server"]