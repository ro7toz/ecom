FROM public.ecr.aws/docker/library/eclipse-temurin:17-jre-alpine

ARG PROJECT_VERSION=1.1.2
WORKDIR /app

COPY notification-service/ .
ADD notification-service/target/notification-service-v${PROJECT_VERSION}.jar app.jar

ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC"

EXPOSE 8086

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
