# CoLive — simple Spring Boot learning project

Spring Boot 3.5, Java 21, Maven, JSP, Spring Data JPA, MySQL, and session-based Spring Security.

This version deliberately stores passwords directly and compares them using NoOpPasswordEncoder, as requested. Use only dummy passwords in a local learning environment. It is not suitable for deployment with real accounts.

## Run

1. Create the database in MySQL: `CREATE DATABASE colive;`
2. Set `DB_USERNAME` and `DB_PASSWORD` (optionally `DB_URL`). The default URL is `jdbc:mysql://localhost:3306/colive`.
3. Run `mvn spring-boot:run`, or `mvn package` followed by `java -jar target/CoLive-0.0.1-SNAPSHOT.war`.
4. Open http://localhost:8081/register, create an account, log in, and complete your profile.

Use two accounts in separate browser sessions to try sending and accepting connection requests. No demo users or passwords are seeded.

## Features and flow

- Register by email and password; session login and POST logout.
- Edit your name, age, occupation, contact number, and lifestyle preferences.
- Create, view, edit, and delete accommodation. Only its owner can edit or delete it.
- Available rooms are managed on the listing form; they cannot exceed total rooms. These are room counts, not bed counts.
- Search by location (case-insensitive substring) and maximum monthly rent in INR.
- Four equally weighted preferences: food, smoking, sleeping, and cleanliness. Each match adds 25 points out of 100. Complete profiles appear in descending score order. This is a simple preference match, not a prediction of relationship success.
- Send, accept, or reject a roommate request. Only the receiver can answer. One request per pair; rejected requests cannot currently be resent.
- View email and phone only through the accepted-connection contact page.
- Authorization is checked on the server; CSRF protection remains enabled.

## Easy code navigation

`controller` receives form input and selects JSP views. `form` contains validation rules and only editable fields. `service` contains the business methods. `repository` uses JpaRepository. `entities` maps users, accommodation, and connection requests to tables.

Start reading: `AccountController` → `UserService` → `UserRepository`. Next: `AccommodationController` and `ConnectionService`. Matching is the small `UserService.score` method.

No JWT, microservices, external recommendation engine, or separate vacancy subsystem. Lifestyle values are stored on User. Views escape user text. Profile forms cannot overwrite IDs, password, or account status.

## Tests

Run `mvn test`. Tests use an isolated in-memory H2 database and never connect to your MySQL database. They cover login, logout, CSRF, registration, profile binding, matching, listing ownership and vacancies, request rules, and accepted-contact access.

Hibernate `ddl-auto=update` is retained for local learning. Existing users will need to complete their new profile fields. Spring Boot supplies compatible dependency versions through the existing parent POM.

## Eclipse / Spring Tools: embedded Tomcat

Refresh CoLive (F5), then Maven → Update Project. A shared `CoLive-Embedded` Java launch configuration is included. Select it in Run → Run Configurations → Java Application. It runs `com.colive.CoLiveApplication` from the CoLive working directory, not TripSync or an external server.

In that configuration's Environment tab, add `DB_USERNAME` and `DB_PASSWORD` for your local MySQL account. Do not enter the literal placeholder `DB_PASSWORD`. Ensure the `colive` database exists. Apply and Run, then open http://localhost:8081.

If startup reports `Access denied for user`, fix the MySQL credentials first. The later Hibernate dialect error is a consequence of the failed database connection. No additional dialect setting fixes invalid credentials.

The project retains executable WAR packaging because JSP requires it, but runs its own embedded Tomcat. External Tomcat and Run on Server are unnecessary. The Eclipse web facet matches the Jakarta Servlet 6.0 descriptor.
