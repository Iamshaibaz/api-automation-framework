FROM maven:3.9.8-eclipse-temurin-17

WORKDIR /automation

COPY pom.xml .

RUN mvn dependency:go-offline

COPY src ./src

CMD ["mvn", "clean", "test"]
