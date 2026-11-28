FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY . .

RUN bash build.sh

EXPOSE 8080

CMD ["java", "-cp", "out:lib/postgresql.jar", "ApiServer"]