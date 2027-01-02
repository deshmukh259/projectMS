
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