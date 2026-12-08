# ---- build stage: compile the Java code and fetch the MySQL driver ----
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY src/ src/
ADD https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar lib/mysql-connector-j.jar
RUN mkdir out && javac -cp lib/mysql-connector-j.jar -d out src/*.java

# ---- run stage: small runtime image ----
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/out out
COPY --from=build /app/lib lib
EXPOSE 8080
CMD ["java", "-cp", "out:lib/mysql-connector-j.jar", "WebServer"]
