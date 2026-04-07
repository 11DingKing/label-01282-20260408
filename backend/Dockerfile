FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests -B

FROM --platform=$TARGETPLATFORM tomcat:9.0-jdk8-temurin
ENV LANG=C.UTF-8
ENV JAVA_OPTS="-Dfile.encoding=UTF-8"
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/point-mall.war /usr/local/tomcat/webapps/ROOT.war
RUN mkdir -p /app/uploads
EXPOSE 8080
CMD ["catalina.sh", "run"]
