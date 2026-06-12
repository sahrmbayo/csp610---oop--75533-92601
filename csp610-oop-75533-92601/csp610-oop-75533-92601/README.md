# CSP610 Object-Oriented Programming Techniques Assignment

## Project Title
SmartLib - Smart Library Management System

## Student Details
**Name:** Sahr Mbayo 
**Name:**
**Email:** mbayo262@gmail.com  
**Phone:** 075088079  
**Course:** Master of Science in Computer Science  
**Module:** CSP610 - Object-Oriented Programming Techniques

## Project Description
SmartLib is a Java 17 object-oriented library management system developed for the CSP610 assignment. The system demonstrates SOLID principles, design patterns, generics, Stream API, concurrency, and modern Java features.

The system manages books, members, loans, reservations, fines, notifications, catalogue operations, event handling, and concurrent return processing.

## Technologies Used
- Java 17+
- Maven
- JUnit 5
- Mockito
- IntelliJ IDEA

## Project Structure

```text
src/main/java/smartlib/
├── domain
├── refactor
├── patterns
│   ├── creational
│   ├── structural
│   └── behavioural
├── generics
├── functional
├── concurrent
└── modern

```
## Main Features

### Task 1: SOLID and Domain Design
- Refactored bad LibraryManager design.
- Implemented core domain entities.
- Applied repository abstraction and dependency injection.
- Tested business rules with JUnit 5.

### Task 2: Design Patterns
- Builder Pattern for Loan creation.
- Decorator Pattern for notification services.
- Observer Pattern for event-driven library events.

### Task 3: Generics
- Generic Catalogue<T>.
- PECS wildcard usage.
- safeCast utility.
- TypeToken reflection example.

### Task 4: Functional Programming
- Stream API analytics.
- Custom collector for loan summaries.
- Predicate and Function composition.

### Task 5: Concurrency
- Concurrent book return processor.
- Thread-safe inventory manager using ReentrantReadWriteLock and Condition.

### Task 6: Modern Java
- Records.
- Sealed interfaces.
- Pattern matching with instanceof.
- Text blocks.
- Switch expressions.
- JPMS module-info.java.