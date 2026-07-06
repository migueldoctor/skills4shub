# SSD Template


## STEP UPDATES:
After running the skill /browserless-test UC-001 a Browse Skills Catalog tests using Vaadin Browserless Testing was created. Here's what was implemented:

Files Created:

1. UseCase annotation - src/main/java/ai/sinai/aivioai/skills/hub/skills4shub/usecase/UseCase.java
  - Annotation for mapping test methods to use case scenarios
2. Test data - src/test/resources/db/migration/V007__uc001_test_data.sql
  - Test user and skills for testing
3. Test class - UC001BrowseSkillsCatalogTest.java
  - 3 test methods covering:
      - Main Success Scenario: Browsing skills catalog with 2 skills (VERIFIED + PENDING)
    - No Skills Available: Empty catalog alternative flow
    - Catalog Unavailable: Error handling verification

Test Results:

Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS

Key Implementation Details:

- Extends AbstractBrowserlessTest (extends SpringBrowserlessTest)
- Uses navigate("skills", SkillListView.class) to navigate to the view
- Uses $() component queries with H2 header as anchor to scope to the correct view
- Uses @BeforeEach to insert test data before each test
- Uses @AfterEach to clean up test data after each test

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