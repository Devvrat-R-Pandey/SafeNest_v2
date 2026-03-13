# SafeNest v2 – Women Safety Alert and Response System

A console-based Java application that provides a safety alert system for women.
Built with modern Java features — Collections, Streams, Lambdas, Optional, and fully tested with JUnit 5.

---

## 📁 Project Structure

```
SafeNest_v2/
├── pom.xml                              # Maven build file + JUnit 5 dependency
└── src/
    ├── main/java/
    │   ├── SafeNestApp.java             # Entry point – main menu
    │   ├── model/
    │   │   ├── Person.java              # Abstract base class
    │   │   ├── AlertSender.java         # Woman raising the alert
    │   │   ├── Volunteer.java           # Volunteer responder
    │   │   └── Alert.java               # Alert entity (Comparable)
    │   ├── exception/
    │   │   ├── AlertNotFoundException.java
    │   │   └── InvalidInputException.java
    │   ├── repository/
    │   │   └── AlertRepository.java     # ArrayList + HashMap + HashSet storage
    │   ├── service/
    │   │   ├── AlertService.java        # Interface
    │   │   └── AlertServiceImpl.java    # Streams, Lambdas, Predicate, Optional
    │   ├── ui/
    │   │   ├── AlertSenderMenu.java     # Alert Sender console menu
    │   │   └── VolunteerMenu.java       # Volunteer console menu
    │   └── util/
    │       └── StringUtil.java          # String helper methods
    └── test/java/
        └── SafeNestAppTest.java         # 20 JUnit 5 unit tests
```

---

## 👥 User Roles

### 🚨 Alert Sender

- Raise a new safety alert with name, location, and message
- Receives a unique Alert ID on successful submission

### 🦸 Volunteer Responder

- View all alerts
- Filter alerts by location
- Respond to an alert (assigns volunteer + adds note)
- Update alert status
- View status summary (count per status)

---

## 🔄 Alert Statuses

| Status       | Meaning                 |
| ------------ | ----------------------- |
| `ACTIVE`     | Alert just submitted    |
| `RESPONDING` | Volunteer is on the way |
| `RESOLVED`   | Situation handled       |
| `DISMISSED`  | Alert closed            |

---

## ▶️ How to Run

### Prerequisites

- Java 17+
- Maven installed (or use IntelliJ's built-in Maven)

### Run the app

1. Open the project in **IntelliJ IDEA** as a Maven project
2. Let IntelliJ download dependencies from `pom.xml`
3. Run `SafeNestApp.java`

## 🧪 Test Coverage (JUnit 5)

| Feature            | ✅ Positive                                 | ❌ Negative                     |
| ------------------ | ------------------------------------------- | ------------------------------- |
| Alert creation     | Valid inputs, ID assignment, capitalisation | Blank name / message / location |
| Find by ID         | Returns correct Optional                    | Empty Optional for unknown ID   |
| Filter by location | Returns matching alerts                     | No match returns empty list     |
| Filter by status   | Predicate returns correct alerts            | —                               |
| Sorting            | Location A-Z, ID ascending                  | —                               |
| Respond to alert   | Status + responder set correctly            | Invalid ID throws exception     |
| Update status      | Status updated correctly                    | Invalid ID throws exception     |
| Status summary     | Correct Map counts                          | Empty map when no alerts        |
| Count alerts       | Returns correct total                       | Returns 0 when empty            |
| equals / hashCode  | Same ID = equal                             | Different ID = not equal        |

---

## 🧠 Concepts Demonstrated

- **OOP** – Abstract class, inheritance, polymorphism, encapsulation
- **Collections** – `ArrayList`, `HashMap`, `HashSet`
- **Generics** – Type-safe `List<Alert>`, `Map<Integer,Alert>`, `Optional<Alert>`
- **Comparable** – `Alert` natural ordering by ID
- **Comparator** – Lambda-based sort by location A-Z
- **Streams** – `filter()`, `sorted()`, `collect()`, `count()`
- **Lambdas** – Used in `filter()`, `forEach()`, `Comparator`
- **Functional Interfaces** – `Predicate<Alert>`, `Function<Alert,String>`
- **Optional** – `ifPresent()`, `ifPresentOrElse()`, `orElseThrow()`
- **Exception Handling** – Custom exceptions, try-catch-finally
- **JUnit 5** – `@Test`, `@BeforeEach`, `@AfterEach`, assertions

---

## 🛠️ Tech Stack

- **Language:** Java 17
- **Build Tool:** Maven
- **Testing:** JUnit 5
- **IDE:** IntelliJ IDEA
- **Storage:** In-memory (Collections)
