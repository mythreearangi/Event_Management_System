# College Event Management System
Java + embedded Jetty (8081) + SQLite + Maven + JUnit + Git/GitHub + Jenkins.

    mvn clean test
    mvn clean package -DskipTests
    java -jar target/event-management-1.0.0-shaded.jar     # http://localhost:8081

| Method | URI | Purpose |
|---|---|---|
| GET/POST | /api/events | list / create |
| DELETE | /api/events/{id} | delete (cascades) |
| GET | /api/events/{id}/capacity | remaining seats |
| GET/POST | /api/registrations[?eventId=X] | list / enrol |
| DELETE | /api/registrations/{id} | cancel |
| GET/POST | /api/students | list / create |
| GET | /api/dashboard | aggregate stats |
