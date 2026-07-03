# SSD Template

## STEP UPDATES:

The skill /flyway-migration reads the entity model and the use case spec and emits a versioned Flyway script under src/main/resources/db/migration/. 
The starter already contains V001__create_app_user.sql, so the skill produces a new version (e.g. V002__create_member_book_loan.sql) for the missing tables, including:

- CREATE TABLE statements
- Primary and foreign keys including
- NOT NULL constraints driven by the validation rules in the entity model
- Useful indexes
- Seed data linking the seeded alice user to a freshly inserted member row

Run ./mvnw compile once after this step — it will start a Testcontainers Postgres, apply the migration, and regenerate the jOOQ metamodel so the next step has typed references to your new tables.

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