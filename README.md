# git_happens 

 

Procrastinot is a study planner and assignment tracker for students. A student adds courses, then assignments with due dates and estimated hours. The app sorts and filters them by priority and due date, flags overdue work, and shows how many hours are due on each day so overloaded days are visible early. 

 

This project is built for COMP-4220 (University of Windsor, Fall 2026) as an Agile team project. 

 

- Repository: https://github.com/COMP4220-PROJECT-F26/git_happens 

- Project board: https://github.com/orgs/COMP4220-PROJECT-F26/projects/11 

 

## 1. Overview and main features 

 

Planned features, one per sprint: 

 

- F1 (Sprint 2): courses and assignments, with saving and loading 

- F2 (Sprint 3): deadlines, priority, overdue detection, "due this week" filter, sorting 

- F3 (Sprint 4): workload per day and overload (conflict) detection 

 

Status: planning (Sprint 1). Details will be added as each feature is built. 

 

## 2. Prerequisites 

 

- Java 17 

- Maven 3.9 or newer 

 

Exact versions will be confirmed once the first build is working. 

 

## 3. Configuration and data setup 

 

To be added in Sprint 2. The app will store its data in a local JSON file, so no database setup is expected. 

 

## 4. How to build 

 

    mvn -B verify 

 

This compiles the code and runs the automated tests. More steps will be added when the GUI exists. 

 

## 5. How to run 

 

To be added in Sprint 2. 

 

## 6. How to run the tests 

 

    mvn test 

 

Tests use JUnit 4. Test design notes will be added in Sprint 2. 

 

## 7. Repository and branches 

| Branch | Purpose |
|---|---|
| main | Stable, reviewed version for demonstration |
| develop | Integration branch for ongoing work |
| feature/* | New functionality |
| bugfix/* | Corrections to defects found in testing |
| patch/* | Small urgent corrections made from main |

 

Every change goes through an issue, a branch and a reviewed pull request. CI runs `mvn -B verify` on every push and pull request. 

 

Evidence links (board, issues, pull requests, Actions runs) will be listed here as the project grows.
