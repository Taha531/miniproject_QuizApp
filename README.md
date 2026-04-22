# 📝 QuizApp - Student Quiz & Exam Management System
### UE23CS352B – Object Oriented Analysis & Design Mini Project

---

## 🏗️ Project Structure

```
QuizApp/
├── pom.xml                          ← Maven build file
└── src/main/java/com/quizapp/
    ├── Main.java                    ← Entry point
    ├── model/                       ← MVC: Model layer
    │   ├── User.java
    │   ├── Quiz.java
    │   ├── Question.java
    │   └── Result.java
    ├── view/                        ← MVC: View layer (Swing UI)
    │   ├── UIHelper.java
    │   ├── LoginView.java
    │   ├── RegisterView.java
    │   ├── TeacherDashboard.java
    │   ├── AddQuestionsView.java
    │   ├── StudentDashboard.java
    │   ├── TakeQuizView.java
    │   └── AdminDashboard.java
    ├── controller/                  ← MVC: Controller layer
    │   ├── AuthController.java
    │   ├── QuizController.java
    │   ├── ResultController.java
    │   └── AdminController.java
    ├── dao/                         ← Data Access Objects (DB layer)
    │   ├── UserDAO.java
    │   ├── QuizDAO.java
    │   └── ResultDAO.java
    ├── factory/                     ← Factory Pattern
    │   └── UserFactory.java
    ├── observer/                    ← Observer Pattern
    │   ├── QuizObserver.java
    │   └── QuizPublisher.java
    ├── decorator/                   ← Decorator Pattern
    │   ├── QuizInterface.java
    │   ├── BasicQuiz.java
    │   └── TimedQuizDecorator.java
    └── util/
        └── DatabaseManager.java     ← Singleton Pattern
```

---

## 🚀 How to Run

### Prerequisites
- Java JDK 11 or higher
- Maven 3.6+

### Steps
```bash
# 1. Clone / unzip the project
# 2. Open terminal in the QuizApp folder
cd QuizApp

# 3. Build the project
mvn clean package

# 4. Run the app
java -jar target/QuizApp-1.0-SNAPSHOT.jar
```

The database file `quizapp.db` is created automatically on first run.

---

## 🔐 Default Login
| Role  | Username | Password |
|-------|----------|----------|
| Admin | admin    | admin123 |

Register new Teacher/Student accounts from the login screen.

---

## 👥 Team Member Responsibilities

| Member | Controller | View | Use Cases |
|--------|-----------|------|-----------|
| Member 1 | AuthController | LoginView, RegisterView | Login (Major), Register (Minor) |
| Member 2 | QuizController | TeacherDashboard, AddQuestionsView | Create Quiz (Major), View Quizzes (Minor) |
| Member 3 | ResultController | StudentDashboard, TakeQuizView | Take Quiz (Major), Score History (Minor) |
| Member 4 | AdminController | AdminDashboard | Manage Users (Major), Leaderboard (Minor) |

---

## 🎨 Design Patterns Used

### 1. Singleton Pattern (Creational)
**File:** `util/DatabaseManager.java`
Ensures only one database connection exists throughout the app lifetime.

### 2. Factory Pattern (Creational)  
**File:** `factory/UserFactory.java`
Centralizes User object creation based on role (ADMIN/TEACHER/STUDENT).

### 3. Decorator Pattern (Structural)
**Files:** `decorator/QuizInterface.java`, `BasicQuiz.java`, `TimedQuizDecorator.java`
Adds timed quiz feature on top of a basic quiz without modifying the original class.

### 4. Observer Pattern (Behavioral)
**Files:** `observer/QuizObserver.java`, `QuizPublisher.java`
StudentDashboard receives live notifications when a teacher publishes a new quiz.

---

## 📐 Design Principles Used

| Principle | Where Applied |
|-----------|--------------|
| **SRP** (Single Responsibility) | Each class has one job: DAO only does DB, Controller only does logic |
| **OCP** (Open/Closed) | New user types can be added in UserFactory without modifying existing code |
| **LSP** (Liskov Substitution) | Admin, Teacher, Student all safely substitute User |
| **DIP** (Dependency Inversion) | Controllers depend on DAOs (abstraction), not raw SQL |

---

## 🏛️ Architecture: MVC

```
┌─────────────────────────────────────────────────────┐
│                    VIEW (Swing UI)                   │
│  LoginView  TeacherDashboard  StudentDashboard  ...  │
└────────────────────┬────────────────────────────────┘
                     │ calls
┌────────────────────▼────────────────────────────────┐
│              CONTROLLER (Business Logic)             │
│   AuthController  QuizController  ResultController   │
└────────────────────┬────────────────────────────────┘
                     │ calls
┌────────────────────▼────────────────────────────────┐
│                    MODEL (Data)                      │
│        DAO → SQLite Database (quizapp.db)            │
└─────────────────────────────────────────────────────┘
```

---

## 📊 UML Diagrams (include these in your report)

Use Case Actors: Admin, Teacher, Student  
Key Use Cases:
- Login / Register
- Create Quiz + Add Questions + Publish Quiz
- Take Quiz + View Scores
- Manage Users + View Reports

