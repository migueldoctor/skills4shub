package ai.sinai.aivioai.skills.hub.skills4shub;

import org.springframework.boot.SpringApplication;

/**
 * This is the main class for the TestSkills4shubApplication. It serves as the entry point for the application when running  ./mvnw spring-boot:test-run
 * It does not contain any test methods itself, but it is used to bootstrap the Spring Boot application context for testing purposes.
 * It works with application.properties (not application-test.properties) to configure the application context for tests. 
 * 
 * TestSkills4shubApplication
 */
class TestSkills4shubApplication {

    // This was the original code that was commented out. It was used to start a PostgreSQL container for testing purposes, but it has been replaced by the TestcontainersConfiguration class
    // once we fixed the issue with connection refused of flyway. The fix was adding in application.properties the following properties:
    //   spring.flyway.connect-retries=10
    //   spring.flyway.connect-retries-interval=2

    // Un Comment to debug if needed:
    
    // static final PostgreSQLContainer postgres;

    // static {
    //     postgres = new org.testcontainers.postgresql.PostgreSQLContainer("postgres:18-alpine");
    //     postgres.start();
    //     System.setProperty("spring.datasource.url", postgres.getJdbcUrl());
    //     System.setProperty("spring.datasource.username", postgres.getUsername());
    //     System.setProperty("spring.datasource.password", postgres.getPassword());
    // }

    public static void main(String[] args) {
       // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.from(Skills4shubApplication::main).with(TestcontainersConfiguration.class)
                .run(args);
    }
}
