# AI-Powered Resume Screener
### Java OOP University Project

---

## Quick Start

### Prerequisites
- **JDK 11 or higher** — [Download here](https://www.oracle.com/java/technologies/downloads/)

### Steps

**Linux / Mac:**
```bash
cd ResumeScreener
chmod +x compile.sh run.sh
./compile.sh
./run.sh
```

**Windows:**
```cmd
cd ResumeScreener
compile.bat
run.bat
```

---

## Project Structure

```
ResumeScreener/
├── src/main/java/com/resumescreener/
│   ├── Main.java                        ← Entry point (interactive menu)
│   ├── model/
│   │   ├── Person.java                  ← Abstract base class
│   │   ├── Candidate.java               ← Extends Person
│   │   ├── Education.java
│   │   ├── Experience.java
│   │   ├── JobDescription.java
│   │   └── ScreeningResult.java
│   ├── parser/
│   │   ├── ResumeParser.java            ← Interface
│   │   ├── TextResumeParser.java        ← Implements ResumeParser
│   │   └── JobDescriptionParser.java
│   ├── factory/
│   │   └── ParserFactory.java           ← Factory Pattern
│   ├── scoring/
│   │   ├── ScoringStrategy.java         ← Interface (Strategy Pattern)
│   │   ├── KeywordMatchingStrategy.java ← 60 pts
│   │   ├── ExperienceWeightStrategy.java← 25 pts
│   │   ├── EducationScoreStrategy.java  ← 15 pts
│   │   └── CompositeScorer.java         ← Composite Pattern
│   ├── observer/
│   │   ├── ScreeningObserver.java       ← Interface
│   │   ├── ScreeningNotifier.java       ← Abstract class
│   │   ├── ProgressTracker.java         ← Observer impl
│   │   └── ReportObserver.java          ← Observer impl
│   ├── service/
│   │   ├── ScreeningEngine.java         ← Singleton Pattern
│   │   └── ScreeningService.java        ← Service layer
│   ├── util/
│   │   ├── FileUtil.java
│   │   ├── ReportGenerator.java
│   │   └── AppConfig.java               ← Singleton Pattern
│   └── exception/
│       ├── ResumeParseException.java
│       ├── InvalidJobDescriptionException.java
│       ├── ScoringException.java
│       ├── ReportGenerationException.java
│       └── ConfigurationException.java
├── data/
│   ├── resumes/          ← Put .txt resume files here (8 samples included)
│   └── jobs/             ← Put .txt job description files here (2 samples included)
├── output/               ← Generated reports saved here
├── config.properties     ← App configuration
├── compile.sh / compile.bat
└── run.sh / run.bat
```

---

## OOP Concepts Used

| Concept           | Where                                              |
|-------------------|----------------------------------------------------|
| Abstraction       | `Person` (abstract), `ResumeParser` (interface), `ScoringStrategy` (interface) |
| Inheritance       | `Candidate extends Person`, `ScreeningEngine extends ScreeningNotifier` |
| Encapsulation     | All model classes — private fields + getters/setters |
| Polymorphism      | `ParserFactory` returns `ResumeParser`; strategies swap at runtime |
| Interface         | `ResumeParser`, `ScoringStrategy`, `ScreeningObserver` |
| Abstract Class    | `Person`, `ScreeningNotifier` |
| Factory Pattern   | `ParserFactory` |
| Strategy Pattern  | `KeywordMatchingStrategy`, `ExperienceWeightStrategy`, `EducationScoreStrategy` |
| Observer Pattern  | `ProgressTracker`, `ReportObserver` subscribe to `ScreeningEngine` |
| Singleton Pattern | `ScreeningEngine`, `AppConfig` |
| Composite Pattern | `CompositeScorer` combines multiple strategies |
| Generics          | `List<ScreeningResult>`, `Map<String, Double>` |
| Exception Handling| 5 custom exception classes, all I/O wrapped in try-catch |
| Collections API   | `ArrayList`, `HashMap`, `LinkedHashMap` throughout |
| Lambda & Streams  | Ranking, filtering, stats in service layer |

---

## Scoring Algorithm

```
Total Score = Keyword Match Score (0-60)
            + Experience Score    (0-25)
            + Education Score     (0-15)
            ─────────────────────────────
                             Max: 100
```

- **Keyword Match:** Candidate's skills vs JD required skills (weighted)
- **Experience:** Years of experience vs minimum required
- **Education:** PhD=15, Master=12, Bachelor=8, Diploma=4

Default shortlist threshold: **50 / 100** (configurable via option 6 in menu)

---

## Resume File Format (`data/resumes/name.txt`)

```
John Doe
john.doe@email.com
+91-9876543210

Summary
Experienced Java developer with 4 years of experience.

Skills
Java, Spring Boot, SQL, REST API, Docker, Git

Education
B.Tech in Computer Science - SVNIT Surat - 2020

Experience
Java Developer at TCS  2020 - 2024
```

## Job Description Format (`data/jobs/job1.txt`)

```
Job Title: Senior Java Developer
Company: Tech Corp

Required Skills:
Java, Spring Boot, SQL, REST API, Docker

2+ years of experience required.
```

---

## Sample Output

```
  ╔══════════════════════════════════════════════════╗
  ║       AI-POWERED RESUME SCREENER  v1.0           ║
  ╚══════════════════════════════════════════════════╝

  [██████████] 100% | Sneha Desai              | Score:  92.5 | ✓ SHORTLISTED
  [██████████] 100% | Arjun Sharma             | Score:  84.0 | ✓ SHORTLISTED
  [████████░░]  80% | Priya Patel              | Score:  61.3 | ✓ SHORTLISTED
  [████░░░░░░]  40% | Ananya Reddy             | Score:  48.2 |   not listed
  [██░░░░░░░░]  20% | Rahul Mehta              | Score:  22.1 |   not listed
```
