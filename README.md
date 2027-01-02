
command to build docker image

./mvnw -pl catalog-service spring-boot:build-image -DskipTests

catalog service

command to build docker image

./mvnw -pl catalog-service spring-boot:build-image -DskipTests
<dockerImageName>projectms-${project.artifactId}</dockerImageName>

name must in lower case

<plugin>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-maven-plugin</artifactId>
				<configuration>
					<image>
						<name>${dockerImageName}</name>
					</image>
				</configuration>


# Create Order API Implementation Guide

A step-by-step walkthrough of implementing and testing the **Create Order API** (`POST /api/orders`) in Spring Boot based on the tutorial (0:05-48:41).

## 1. Create JPA Entities and Repository (03:21-11:09)

*   **Review Flyway Migrations**: Start from existing Flyway scripts defining the `orders` and `order_items` tables, auto-generated primary keys, order numbers, user info, and statuses (03:21-04:05).
*   **Build Order & Order Item Entities**: Create package-protected JPA entities with a one-to-many relationship from order to order items and a non-optional many-to-one mapping back (04:15-04:53, 09:08-09:48).
*   **Use Java Records as Embeddables**: Model customer details and delivery address as Java records with Bean Validation constraints, mapping fields via `@AttributeOverrides` without needing `@Embeddable` in Hibernate 6.2+ (04:55-08:02).
*   **Configure Timestamps & Status Enum**: Map order status as a string enum, set creation timestamps to non-updatable (`updatable = false`), and track updates (08:04-09:07).
*   **Create Aggregate Root Repository**: Add a `JpaRepository` only for the order aggregate root so changes flow through the order entity (09:51-11:09).

## 2. Add Placeholder Security Service (11:09-11:42)

*   **Stub Logged-In User**: Create a `SecurityService` with a `getLoginUsername()` method returning a static username until real security is wired up (11:09-11:42).

## 3. Implement Controller, Payload DTOs, and Service (11:43-18:36)

*   **Define Request & Response Records**: Create a dedicated `CreateOrderRequest` record (with `@NotEmpty` and `@Valid` for nested validation) rather than exposing entity or order DTO fields like generated IDs or order numbers (12:37-15:36).
*   **Keep Controller Thin**: Map `OrderController` to `/api/orders`, retrieve the current username, delegate to `OrderService`, and return the created order number (11:49-12:36, 15:39-16:22).
*   **Implement Transactional Service & Mapper**: Annotate `OrderService` with `@Transactional`, map the request to an order entity with a generated UUID order number and `NEW` status, set the username, and save via `OrderRepository` (16:22-18:36).

## 4. Customize Validation Error Responses with ProblemDetails (18:37-21:08)

*   **Override Exception Handling**: Override `MethodArgumentNotValidException` handling in the global exception handler instead of relying solely on default error formatting (18:37-20:06).
*   **Return ProblemDetails with Errors**: Collect validation messages into a `ProblemDetails` response with HTTP `400 Bad Request` and a custom `errors` property (20:07-21:08).

## 5. Manual Verification in Postman (21:09-22:36)

*   **Test Valid & Invalid Payloads**: Start the app with infrastructure running, submit a valid `POST /api/orders` payload to verify HTTP `201 Created` and a generated order number, and test missing required fields like `country` to check `400 Bad Request` error details (21:09-22:36).

## 6. Write Integration Tests with Testcontainers (22:43-29:39)

*   **Extend Base Integration Test**: Use `@SpringBootTest` with the shared test base class, PostgreSQL and RabbitMQ containers, and dynamic port binding for RestAssured (22:43-26:17).
*   **Group Tests with `@Nested` & Multi-Line Strings**: Organize create-order tests in a `@Nested` class, using text blocks to assert `201 Created` on valid requests and `400 Bad Request` on invalid data (26:19-29:39).

## 7. Write Controller Slice Unit Tests & Use Instancio (29:40-47:05)

*   **Use `@WebMvcTest` & Mock Beans**: Load only `OrderController` with `@WebMvcTest`, mock `OrderService` and `SecurityService` via `@MockBean`, and use `MockMvc` plus Jackson `ObjectMapper` for fast validation tests (29:40-34:25).
*   **Centralize Test Data & Parameterize Cases**: Build a `TestDataFactory` with clear helper methods and run `@ParameterizedTest` with `@MethodSource` and `Named` arguments for invalid customer, address, and item cases (34:26-41:25).
*   **Generate Test Data with Instancio**: Use *Instancio* (`Instancio.of(...).create()`) with field generators, regex/character patterns, and `oneOf` lists to avoid repetitive boilerplate while customizing invalid fields (41:26-47:05).

## 8. Planned Follow-Ups (47:06-48:41)

*   **Upcoming Enhancements**: Future steps cover validating product codes and prices against the catalog service, adding Resilience4j circuit breakers and retries, and publishing order-created events to RabbitMQ (47:06-48:41).

# Circuit breaker


resilience4j:
retry:
backends:
catalog-service:
max-attempts: 5
wait-duration: 2s
retry-exception-predicate: com.pd.boot_order_service.web.exception.Ignore4xxPredicate # this will ignore bad request from retries
ignore-exceptions: # [o not retry when the circuit is open] here this is very important , when circuit is open that tim it will wait for 4*2 sec  when we provide  ignore-exceptions then it will not wait , it will immediately return without wait
- io.github.resilience4j.circuitbreaker.CallNotPermittedException
circuitbreaker:
backends:
catalog-service:
sliding-window-type: COUNT_BASED
sliding-window-size: 6
minimum-number-of-calls: 4
wait-duration-in-open-state: 110s
permitted-number-of-calls-in-half-open-state: 2
failure-rete-threshold: 50


explanation:
Circuit breaker properties
Property	Meaning
sliding-window-type: COUNT_BASED	Judge by the last N calls
sliding-window-size: 6	N is 6
minimum-number-of-calls: 4	No decision before 4 recorded calls
failure-rate-threshold: 50	Open when at least 50% fail
wait-duration-in-open-state: 110s	Reject calls for 110s
permitted-number-of-calls-in-half-open-state: 2	Then allow 2 trial calls to decide: close or reopen
What happens when the catalog service is down
Retry wraps the circuit breaker, so every attempt counts as a call. Starting with an empty window:
1.  Attempts 1 to 4 fail, with 2s between them. The breaker opens after the 4th.
2.  Attempt 5 is rejected with CallNotPermittedException. Retry ignores it and the fallback runs. This first request takes about 8s plus the HTTP call time.
3.  Later requests within 110s go to the fallback almost immediately.
4.  After 110s, the next calls are trials (half-open). These can wait for the full timeout.
    Mistakes we hit
    • failure-rete-threshold is a typo for failure-rate-threshold.
    • gnore-exceptions is a typo for ignore-exceptions.
    • Use instances, the current name for backends.
    • Without ignoring CallNotPermittedException, an open circuit still waits 4 × 2s = 8s.


# WireMock + Testcontainers + Spring Boot: Integration Test Notes

## 1. The big picture

**Goal:** test the order service for real, while faking the external catalog service.

```
RestAssured ──HTTP──> Order service (Spring Boot, random port)
                            │
                            │ orders.catalog-service-url
                            ▼
                      WireMock container  <── stubs sent by WireMock.stubFor()
```

| Piece | Job |
|---|---|
| `WireMockContainer` | Runs a fake HTTP server in Docker |
| `WireMock.configureFor` | Points the Java stubbing client at that server |
| `@DynamicPropertySource` | Points the application at that server |
| `RestAssured.port` | Points the test client at the application |
| `stubFor` | Says "for this request, return this response" |

## 2. Code walkthrough

### Container

```java
static WireMockContainer wireMockContainer =
        new WireMockContainer("wiremock/wiremock:3.5.2-alpine");
```

- `static`: one instance shared by all test methods.
- Pinned image tag: repeatable builds.
- Needs Docker locally and in CI.

### Start and configure

```java
@BeforeAll
static void beforeAll() {
    wireMockContainer.start();
    WireMock.configureFor(wireMockContainer.getHost(), wireMockContainer.getPort());
}
```

- The host port is random, so never hardcode it.
- Without `configureFor`, the static client talks to `localhost:8080`.

### Dynamic property

```java
registry.add("orders.catalog-service-url", wireMockContainer::getBaseUrl);
```

- Takes a `Supplier`, so the URL is read lazily, when Spring needs it.
- Overrides the value in `application.properties`.
- `System.out.println("");` does nothing. Delete it.

### RestAssured port

`port` is normally `@LocalServerPort int port;` with `@SpringBootTest(webEnvironment = RANDOM_PORT)`.

## 3. Bugs and traps in this code

| # | Problem | Effect | Fix |
|---|---|---|---|
| 1 | `%S` for name | `"Laptop"` becomes `"LAPTOP"` | Use `%s`, or better, Jackson |
| 2 | `%f` uses the default locale | In `de_DE`, `10,500000` is invalid JSON | Serialize with Jackson |
| 3 | `price.doubleValue()` | Can lose precision; `%f` keeps 6 decimals | Keep `BigDecimal` |
| 4 | Hand-built JSON | Quotes or backslashes in `name` break it | Serialize with Jackson |
| 5 | `urlMatching` is a regex | `.` matches any character; query strings break the match | `urlEqualTo` or `urlPathEqualTo` |
| 6 | No reset between tests | Stubs and request counts leak across tests | `WireMock.reset()` in `@BeforeEach` |

## 4. Improved version

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class AbstractIT {

    static final WireMockContainer wireMockContainer =
            new WireMockContainer("wiremock/wiremock:3.5.2-alpine");

    private static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        wireMockContainer.start(); // singleton: once per JVM
    }

    @LocalServerPort
    int port;

    @BeforeAll
    static void configureWireMockClient() {
        WireMock.configureFor(wireMockContainer.getHost(), wireMockContainer.getPort());
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("orders.catalog-service-url", wireMockContainer::getBaseUrl);
    }

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        WireMock.reset();
    }

    protected static void mockGetProductByCode(String code, String name, BigDecimal price)
            throws JsonProcessingException {
        String body = MAPPER.writeValueAsString(
                Map.of("code", code, "name", name, "price", price));

        WireMock.stubFor(WireMock.get(WireMock.urlEqualTo("/api/products/" + code))
                .willReturn(WireMock.okJson(body))); // 200 + JSON content type
    }
}
```

`Map.of` rejects nulls. To test a null field, write the JSON body directly.

## 5. Practical scenarios to add

```java
// Product not found
stubFor(get(urlEqualTo("/api/products/X"))
        .willReturn(aResponse().withStatus(404)));

// Downstream error
stubFor(get(urlEqualTo("/api/products/X"))
        .willReturn(serverError()));

// Slow response, to test the client timeout
stubFor(get(urlEqualTo("/api/products/X"))
        .willReturn(ok().withFixedDelay(5_000)));

// Broken connection
stubFor(get(urlEqualTo("/api/products/X"))
        .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

// Check that the call happened (use 3 if you expect 3 attempts)
verify(1, getRequestedFor(urlEqualTo("/api/products/X")));
```

Also test: malformed JSON, empty body, missing fields, wrong price in the order request.

## 6. Edge cases

- **`@Testcontainers` + `@Container` in a shared base class:** the container stops after each test class, but Spring may reuse the cached context with the old URL. Use the singleton pattern.
- **`@TestInstance(PER_CLASS)` with start in `@BeforeAll`:** the context can load before the container starts, so reading the mapped port fails. Start in a static block.
- **Unmatched request:** WireMock returns 404. Your app may report "product not found" when the real problem is a wrong stub.
- **Parallel tests:** a shared server means one test's stubs or reset can affect another.
- **Retry or circuit breaker:** breaker state can carry over between tests. Reset it too.
- **Codes with spaces or special characters:** the request URL is encoded, so the stub must match the encoded form.

## 7. Active recall

Answer aloud before opening each one.

<details><summary>1. Why is the container static?</summary>

So it is shared across test methods and available to the static `@BeforeAll` and `@DynamicPropertySource` methods.
</details>

<details><summary>2. configureFor vs @DynamicPropertySource?</summary>

`configureFor` tells the test's stubbing client where WireMock is. The property tells the application where it is.
</details>

<details><summary>3. Why wireMockContainer::getBaseUrl and not getBaseUrl()?</summary>

`registry.add` expects a `Supplier`. The value is resolved later, and passing a `String` would not compile.
</details>

<details><summary>4. What is the difference between %s and %S?</summary>

`%S` converts the result to upper case.
</details>

<details><summary>5. Why can %f break a test only on some machines?</summary>

It formats with the default locale, which may use a comma as the decimal separator.
</details>

<details><summary>6. urlEqualTo vs urlPathEqualTo vs urlMatching?</summary>

Exact path and query; exact path only, ignoring the query; regex over path and query.
</details>

<details><summary>7. A test passes alone but fails in the suite. Why might that be?</summary>

Leftover stubs or request counts, circuit breaker state, or a cached context holding a stopped container's URL.
</details>

<details><summary>8. Why is RestAssured.port set in @BeforeEach?</summary>

`port` is an instance field injected by Spring, and `RestAssured.port` is a global static that another class may have changed.
</details>

<details><summary>9. WireMock vs Mockito for the catalog client?</summary>

Mockito replaces the Java object. WireMock tests the real HTTP call: URL, headers, serialization, timeouts and error handling.
</details>

## 8. Practice tasks

- [ ] Write `mockProductNotFound(code)` and assert your API's error response.
- [ ] Add a timeout test with `withFixedDelay`.
- [ ] Verify the retry count for a 500 response.
- [ ] Run the tests with `-Duser.language=de -Duser.country=DE` against the original code.