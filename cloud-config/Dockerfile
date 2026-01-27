
FROM public.ecr.aws/docker/library/eclipse-temurin:17-jre-alpine
ARG PROJECT_VERSION=1.1.3
RUN mkdir -p /home/app
WORKDIR /home/app
COPY cloud-config/ .
ADD cloud-config/target/cloud-config-v${PROJECT_VERSION}.jar cloud-config.jar
EXPOSE 9296
ENTRYPOINT ["java", "-jar", "cloud-config.jar"]


