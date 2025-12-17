FROM gradle:8.11.1-jdk21-corretto AS build

WORKDIR /app

COPY . .

RUN gradle clean build -x test

FROM eclipse-temurin:21-jdk
LABEL maintainer="tungvd"

# add user
RUN groupadd nv
RUN useradd nv -g nv -m -s /bin/bash
RUN echo "nv:dream" | chpasswd
WORKDIR /app
# setup
ADD ./files/etc/profile /etc/profile
ENV TZ=Asia/Ho_Chi_Minh
ENV LANG=C.UTF-8
VOLUME /tmp
COPY --from=build /app/build/libs/*.jar app.jar
RUN sh -c 'touch app.jar'
ENV JAVA_OPTS=""
EXPOSE 8080
EXPOSE 5005
ENTRYPOINT [ "sh", "-c", "java $JAVA_OPTS --add-opens java.base/java.io=ALL-UNNAMED -jar app.jar" ]