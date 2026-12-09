# epost-openapi-proxy-sample-application

A runnable [Spring Boot](https://spring.io/projects/spring-boot) application hosting
[epost-openapi-proxy](https://github.com/jinahya/epost-openapi-proxy), a proxy for `openapi.epost.go.kr` built on
[Spring Cloud Gateway](https://spring.io/projects/spring-cloud-gateway).

`epost-openapi-proxy` is an *application module*: it provides the routes, the filter that adds the `ServiceKey`, and the
REST API (plain JSON) under `/api`, but no application class (`@SpringBootApplication`) and no application properties.
This application supplies both, wrapping the module into a dedicated proxy application, and serves as a reference for
doing the same in your own application.

## What this application adds

| Feature            | Setting                                                                                                    |
|--------------------|------------------------------------------------------------------------------------------------------------|
| Routes             | imported from `classpath:epost-openapi-proxy-routes.yaml`, bundled in `epost-openapi-proxy`                |
| Response caching   | Spring Cloud Gateway's in-memory local response cache on every route: up to `32MB`, entries live for `8m` |
| `/api` caching     | `@EnableCaching` with Caffeine (`async` mode): up to `1024` entries per cache, entries live for `1h`       |
| Upstream timeouts  | connect: `1024` ms, response: `PT8S`                                                                       |
| Service key        | read from the `SERVICE_KEY` environment variable                                                           |
| Error bodies       | RFC 9457 problem details (e.g. an upstream error on `/api` becomes a `502` with `returnCode` and `errMsg`) |
| Profiles           | `development` (default) turns on wire logging; `production` turns it off                                  |
| Log masking        | `logback-spring.xml` replaces the service key in log messages with `****`                                  |
| API docs           | Swagger UI (`/swagger-ui.html`) and OpenAPI (`/v3/api-docs`), with actuator endpoints included             |

Most of these settings are in [`src/main/resources/application.yaml`](src/main/resources/application.yaml); the
per-profile ones are in [`application-development.yaml`](src/main/resources/application-development.yaml) and
[`application-production.yaml`](src/main/resources/application-production.yaml). The `/api` caching is turned on, and
its `CacheManager` chosen over the gateway's, in
[`Application`](src/main/java/com/github/onacit/epost/openapi/proxy/Application.java).

Both caches are held in each instance's memory. Instances don't share them, and a restart clears them.

### What gets cached on `/postal/...`

Spring Cloud Gateway caches only bodyless `GET` requests whose responses are `200`, `206`, or `301`, and it skips
responses the upstream marks with `Cache-Control: no-store` or `private`. Every route in this application is `GET`.
The cache key includes the full query string, so requests that differ in any parameter are cached separately.

The upstream reports most errors, such as an unregistered service key (`<returnCode>30</returnCode>`), inside a `200`
response. Those responses are cached too and are served for up to `8m`, even after the cause is fixed. Restart the
application to clear them.

On `/api/...`, failed upstream responses (including `200` responses that carry an error) are not cached. Set
`spring.cache.type=none` to turn the `/api` caching off.

### Checking that the cache works

Send the same request twice:

```commandline
$ URL='http://localhost:8080/postal/retrieveNewAdressAreaCdService/retrieveNewAdressAreaCdService/getNewAddressListAreaCd?searchSe=road&srchwrd=%EC%84%B8%EC%A2%85%EB%A1%9C'
$ curl -s -o /dev/null -D - -w 'time=%{time_total}\n' "$URL"
$ curl -s -o /dev/null -D - -w 'time=%{time_total}\n' "$URL"
```

A cached response has these signs:

* it has a `Cache-Control: max-age=<seconds-left>` header, whose value is at most `480` (the `8m` time-to-live) and decreases as the entry ages
* its `Date` header is the same as the first response's
* it comes back in a few milliseconds, without a round trip to `openapi.epost.go.kr`

To count the calls that actually reach the upstream, run with
`--args='--logging.level.reactor.netty.http.client=DEBUG'`. A cache hit adds no `WRITE` line from
`reactor.netty.http.client.HttpClient`. The service key in those lines is printed as `****`.

## Requirements

* Java 25 or later
* nothing else; the Gradle wrapper (`./gradlew`) downloads Gradle, and a Java 25 toolchain is picked up from the local
  installations
* A service key (`인증키`) issued by [공공데이터포털](https://www.data.go.kr)

## How to run

```commandline
$ SERVICE_KEY=<your-own-URL-DECODED-service-key> ./gradlew bootRun
```

Use the URL-**decoded** form of the key.

To run with the `production` profile:

```commandline
$ SERVICE_KEY=<your-own-URL-DECODED-service-key> ./gradlew bootRun --args='--spring.profiles.active=production'
```

To build an executable jar and run it:

```commandline
$ ./gradlew build
$ SERVICE_KEY=<your-own-URL-DECODED-service-key> java --enable-native-access=ALL-UNNAMED -jar build/libs/epost-openapi-proxy-sample-application-0.0.1-SNAPSHOT.jar
```

The application listens on port `8080`.

| Path                    | Description                                                              |
|-------------------------|--------------------------------------------------------------------------|
| `/postal/...`           | proxied to `http://openapi.epost.go.kr/postal/...` with `ServiceKey` added |
| `/trace/...`            | proxied to `http://openapi.epost.go.kr/trace/...` with `ServiceKey` added  |
| `/api/...`              | REST API (JSON, NDJSON) provided by `epost-openapi-proxy`                |
| `/swagger-ui.html`      | Swagger UI                                                               |
| `/v3/api-docs`          | OpenAPI document                                                         |
| `/actuator/health`      | health check                                                             |
