# SSD Template


## STEP UPDATES:
In this step we don't run any skill. We just prepare the project by creating the file AbstractBrowserlessTest.java 

- AbstractBrowserlessTest.java must be created on test/java/ai/sinai/aivoiai/skills/hub/skills4shub/core/ui
- This file is required by the skill in order to properly create the test case using the skills
- The content of this file must be always the same no matter the project (excluging the import of the TestcontainersConfiguration which will be updated accordingly)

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