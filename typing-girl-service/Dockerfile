FROM eclipse-temurin:21-jdk-jammy

LABEL org.opencontainers.image.authors="shaoyingle@aukeys.com"

ENV TZ=Asia/Shanghai
RUN ln -snf "/usr/share/zoneinfo/$TZ" /etc/localtime && echo "$TZ" > /etc/timezone

WORKDIR /app
ADD https://arthas.aliyun.com/arthas-boot.jar /arthas-boot.jar
COPY typing-girl-web/target/typing-girl-web-*.jar /app/app.jar

EXPOSE 19379

ENV JAVA_OPTS="-XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -Xms2g -Xmx2g -Xmn512m -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=256m -XX:HeapDumpPath=/data/logs/dump/dump.dump -Duser.timezone=Asia/Shanghai"
ARG SPRING_PROFILES_ACTIVE=test
ENV SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE}

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar \"$@\"", "--"]
