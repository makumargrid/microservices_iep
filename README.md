# Library Management System

A clean Java project demonstrating **JUnit 5 unit testing** and **Jacoco code coverage**.

## Project Structure

```
library-management/
├── pom.xml
└── src/
    ├── main/java/com/library/
    │   ├── model/
    │   │   ├── Book.java           # Book entity with availability tracking
    │   │   └── Member.java         # Member entity with borrow limit logic
    │   ├── service/
    │   │   └── LibraryService.java # Core business logic (borrow, return, search)
    │   └── exception/
    │       ├── BookNotFoundException.java
    │       └── MemberNotFoundException.java
    └── test/java/com/library/
        ├── model/
        │   ├── BookTest.java       # 14 unit tests for Book
        │   └── MemberTest.java     # 13 unit tests for Member
        └── service/
            └── LibraryServiceTest.java  # 30 unit tests for LibraryService
```

## Prerequisites

- Java 11 or higher
- Maven 3.6+

Verify with:
```bash
java -version
mvn -version
```

## Running Tests

```bash
# Run all tests
mvn test

# Run tests + generate Jacoco HTML report
mvn verify
```

## Viewing Coverage Report

After running `mvn verify`, open the Jacoco report in your browser:

```
target/site/jacoco/index.html
```

The project is configured with a **minimum 80% line coverage** threshold.

## What's Tested

| Class | Tests |
|---|---|
| `Book` | Constructor validation, availability tracking, borrow/return state |
| `Member` | Constructor validation, borrow limits, return logic, immutability |
| `LibraryService` | Book/member management, search, borrowing flows, edge cases |

## Key Features Demonstrated

- **JUnit 5** — `@Test`, `@BeforeEach`, `@ParameterizedTest`, `@ValueSource`
- **Assertions** — `assertEquals`, `assertTrue`, `assertThrows`, `assertFalse`
- **Jacoco** — line coverage report + minimum coverage enforcement
- **Custom exceptions** — `BookNotFoundException`, `MemberNotFoundException`
- **Edge case testing** — null inputs, boundary conditions, duplicate borrows

## My Learnings

By completing this project, I have gained practical, hands-on experience and learned:
- **Unit Testing Fundamentals:** How to properly structure tests, mock behavior (conceptually), and ensure individual components work as expected before integrating them.
- **Advanced JUnit 5 Concepts:** I learned how to use advanced features like `@ParameterizedTest` and `@ValueSource` to run the same test multiple times with different inputs, reducing code duplication.
- **Code Coverage & Quality Gates:** I successfully integrated Jacoco into a Maven project. I learned how to generate HTML coverage reports and strictly enforce a minimum quality threshold (80% coverage) during the build lifecycle.
- **Java Exception Handling in Tests:** I learned how to use `assertThrows` to verify that my business logic appropriately throws custom exceptions (`BookNotFoundException`, `MemberNotFoundException`) under invalid conditions.
- **Maven Build Lifecycle:** I deepened my understanding of Maven phases, specifically the difference between `mvn test` (just running tests) and `mvn verify` (running tests, generating coverage reports, and enforcing thresholds).

