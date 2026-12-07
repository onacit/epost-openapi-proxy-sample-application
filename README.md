# epost-openapi-proxy-sample-application

A runnable [Spring Boot](https://spring.io/projects/spring-boot) application hosting
[epost-openapi-proxy](https://github.com/jinahya/epost-openapi-proxy), a proxy for `openapi.epost.go.kr` built on
[Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway).

`epost-openapi-proxy` is a library: it has no `main` class and no executable jar. It provides the routes, the
filter that adds the `ServiceKey`, the REST/HAL API under `/api`, and per-profile configuration files. This application
runs it, configures it for deployment, and serves as a reference for embedding the library in your own application.

## What this application adds

| Feature           | Setting                                                                                                                |
|-------------------|------------------------------------------------------------------------------------------------------------------------|
| Response caching  | Spring Cloud Gateway's in-memory local response cache on every route: up to `32MB`, entries live for `8m`              |
| Upstream timeouts | connect: `1024` ms, response: `PT8S`                                                                                   |
| Service key       | read from the `SERVICE_KEY` environment variable                                                                       |
| Profiles          | `development` (default) and `production`; `production` turns off wire and request-line logging                         |
| API docs          | Swagger UI (`/swagger-ui.html`) and OpenAPI (`/v3/api-docs`), with actuator endpoints included                         |

All of these settings are in [`src/main/resources/application.yaml`](src/main/resources/application.yaml).

The response cache is held in each instance's memory. Instances don't share it, and a restart clears it.

## Requirements

* Java 25 or later
* Maven 3.6.3 or later
* A service key (`인증키`) issued by [공공데이터포털](https://www.data.go.kr)

## How to run

```commandline
$ SERVICE_KEY=<your-own-URL-DECODED-service-key> mvn spring-boot:run
```

Use the URL-**decoded** form of the key.

To run with the `production` profile:

```commandline
$ SERVICE_KEY=<your-own-URL-DECODED-service-key> mvn spring-boot:run -Dspring-boot.run.profiles=production
```

The application listens on port `8080`.

| Path                    | Description                                                              |
|-------------------------|--------------------------------------------------------------------------|
| `/postal/...`           | proxied to `http://openapi.epost.go.kr/postal/...` with `ServiceKey` added |
| `/api/...`              | REST/HAL API provided by `epost-openapi-proxy`                           |
| `/swagger-ui.html`      | Swagger UI                                                               |
| `/v3/api-docs`          | OpenAPI document                                                         |
| `/actuator/health`      | health check                                                             |
