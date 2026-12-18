# syntax=docker/dockerfile:1

# Build notes:
# - Cache mounts (--mount=type=cache) keep the Gradle, npm and Next.js caches across builds,
#   so editing build.gradle / package-lock.json no longer means re-downloading everything.
# - Every long build step runs under `timeout`, so a hung build fails fast instead of
#   blocking forever. (BuildKit merges identical in-flight steps, so one hung build would
#   otherwise also stall every later `docker compose up --build`.)

FROM gradle:8.13-jdk17-alpine AS backend-build
WORKDIR /workspace/backend
ENV GRADLE_USER_HOME=/home/gradle/.gradle

COPY backend ./
RUN --mount=type=cache,id=tulydigital-gradle,target=/home/gradle/.gradle \
    timeout 900 gradle bootJar --no-daemon -x test

FROM eclipse-temurin:17-jre-alpine AS backend
WORKDIR /app
COPY --from=backend-build /workspace/backend/build/libs/TuliDigital.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM node:22-alpine AS frontend-build
WORKDIR /workspace/frontend
ENV NEXT_TELEMETRY_DISABLED=1

COPY frontend/package.json frontend/package-lock.json ./
RUN --mount=type=cache,id=tulydigital-npm,target=/root/.npm \
    timeout 600 npm ci --prefer-offline --no-audit --no-fund
COPY frontend ./
ARG NEXT_PUBLIC_API_BASE_URL=/
ENV NEXT_PUBLIC_API_BASE_URL=${NEXT_PUBLIC_API_BASE_URL}
RUN --mount=type=cache,id=tulydigital-next,target=/workspace/frontend/.next/cache \
    timeout 600 npm run build

FROM nginx:1.27-alpine AS frontend
COPY --from=frontend-build /workspace/frontend/out/ /usr/share/nginx/html/
COPY frontend/nginx/default.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
