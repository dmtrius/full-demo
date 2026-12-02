# Copilot instructions

## Project shape

This is primarily a Java 26 Maven/Spring Boot 4.2 demo application. The main entry point is `src/main/java/com/example/demo/DemoApplication.java`. The conventional application layers live under `com.example.demo.controller`, `service`, `repository`, and `entity`; Spring configuration is in `config`, WebSocket beans are in `beans`, and Kafka listeners/producers are split across `kafka` and `config`.

The repository also contains a large collection of standalone experiments under `src/main/java/com/example/demo/apps/` (algorithms, concurrency, load balancers, Kafka, ML, JNI, and language/Java feature demos). Treat changes in `apps/` as isolated unless the request explicitly names an application package; do not infer that every class under `apps/` is wired into the Spring context.

The app exposes HTTPS on port `8843` using `src/main/resources/keystore.p12`. Default infrastructure dependencies are PostgreSQL, Kafka, Keycloak, and Redis. Docker Compose starts the application and those services. Static browser experiments are under `src/main/resources/static/`.

## Build and run

- Use the Maven wrapper: `.\mvnw.cmd`.
- The POM targets Java 26 and enables preview features in the compiler. Use a JDK 26 toolchain; a newer JDK may reject the configured `release 26` plus `--enable-preview` combination.
- Build/package: `.\mvnw.cmd clean package`
- Compile only: `.\mvnw.cmd compile`
- Start the application: `.\mvnw.cmd spring-boot:run`
- The packaged application can be run with `java -jar target/demo-0.0.1-SNAPSHOT.jar`.
- Start the local service stack: `docker compose up --build`
- Stop the stack: `docker compose down`

There is no configured Checkstyle, PMD, SpotBugs, or other lint plugin in `pom.xml`. Use Maven compile/test as the repository's primary validation.

## Tests

- Run the full Maven test suite: `.\mvnw.cmd test`
- Run one test class: `.\mvnw.cmd -Dtest=ClientsServiceTest test`
- Run one test method: `.\mvnw.cmd -Dtest=ClientsServiceTest#testGetClientById test`
- Run several named test classes: `.\mvnw.cmd -Dtest=ClientsServiceTest,App40Test test`

JUnit 5 and Mockito are used for unit tests. Spring Boot tests use `@SpringBootTest`; MockMvc tests use `@AutoConfigureMockMvc`; service tests commonly use Mockito extension-based unit setup.

Tests marked `test` use `src/test/resources/application-test.properties` and an H2/JDBC test setup, while some integration tests use `@ActiveProfiles("test")` and Testcontainers. Docker must be available for Testcontainers/PostgreSQL-backed tests. Integration tests include `ClientsServiceIntegrationTest` and `ClientE2ETest`; keep external-service-dependent tests separate from plain unit tests.

Benchmark classes such as JMH tests are part of the test source tree and may require explicit class selection rather than running in a normal unit-test pass.

## Configuration and integration boundaries

- `src/main/resources/application.yml` contains the default datasource, Redis, Kafka, Keycloak, SSL, logging, and management configuration.
- `docker-compose.yml` supplies container hostnames and environment overrides (`SPRING_DATASOURCE_URL`, `SPRING_KAFKA_BOOTSTRAP_SERVERS`, `SPRING_KEYCLOAK_URL`, `SPRING_REDIS_URL`).
- PostgreSQL is the normal runtime datasource. H2 settings in `src/test/resources/application-test.properties` are test-local.
- SQL initialization is enabled and loads `src/main/resources/data/schema.sql` and `data/data.sql`; corresponding test files live under `src/test/resources/data/`.
- Keycloak OAuth2 resource-server/client settings and the digital `!digital` profile affect security behavior. Changes to `/api/**` access or JWT handling belong in `config/SecurityConfig.java` and `config/SecurityConfigDigital.java`.
- Redis and Caffeine cache names are declared through Spring cache annotations and configuration; when changing cache keys or eviction behavior, check both `CacheConfig.java` and the `@Cacheable`/`@CacheEvict` call sites.
- Kafka listener configuration is in `KafkaConsumerConfig.java` and `KafkaProducerConfig.java`; topic/group properties are driven by `application.yml`.

## Code conventions

- Use constructor injection for Spring components. The application consistently injects services/repositories through final fields and constructors rather than field injection.
- Controllers expose REST endpoints in `com.example.demo.controller`; keep repository access and business operations in `service` implementations, and reuse JPA repositories from `repository`.
- JPA entities use Jakarta Persistence annotations and Lombok `@Data`. Preserve bidirectional entity relationships with `JsonManagedReference`/`JsonBackReference` patterns and helper methods that maintain both sides.
- Native SQL is used in repository interfaces when a native query is required. Keep native column assumptions aligned with the entity mappings and SQL under `src/main/resources/data/`.
- Transaction propagation is demonstrated explicitly in `ClientsService`; preserve transaction annotations and propagation choices when modifying those methods.
- Spring configuration classes are concentrated in `config/` and use Java `@Bean` definitions. Profile-specific variants use `@Profile`.
- The `apps/` package is a playground for unrelated demos. Avoid moving or heavily refactoring classes there unless the request is specifically about that example.
