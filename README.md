# SSD Template


## STEP UPDATES:
Execute the skill /implement UC-001 so the skill reads the use case spec, the entity model, and the generated jOOQ classes, and produces:

- A jOOQ-based repository (BookRepository) in the domain package
- A service layer if the flow needs business logic
- A Vaadin view (SearchCatalogView) in the ui package, wired to MainLayout
- DTOs / records for the data passed between layers

Run the app via TestApplication (in this case TestSkills4shubApplication.java) from your IDE and click through the flow. You should be able to type a query, see the Grid filter, and see the results sorted as the spec requires.

NOTE: In some IDE's like visual studio, the gereated classes might not be recognized by the editor. In this case run ./mvnw generate-sources


## 1. Configure Environment on macOS

Set up Java and Testcontainers environment variables:

```bash
sdk use java 25.0.3-tem

export DOCKER_HOST="unix://$HOME/.rd/docker.sock"
export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
export TESTCONTAINERS_HOST_OVERRIDE=$(rdctl info --field ip-address)
```

To unset the Testcontainers host override:

```bash
unset TESTCONTAINERS_HOST_OVERRIDE
```


---

## 2. Run the Application

This runs the app in test mode running the class: TestSkills4shubApplication

```bash
./mvnw spring-boot:test-run
```

---

## 3. Run the tests

This runs the tests starting on: Skills4shubApplicationTests

```bash
./mvnw test
```


# Cleanup

## Clean Maven build

```bash
mvn clean
```

## Check running PostgreSQL containers

```bash
docker ps -a | grep postgres
```

## Remove PostgreSQL containers

```bash
docker rm -f $(docker ps -aq --filter ancestor=postgres)
```