<h1 align="center">Procrastinot</h1>

<p align="center">
  <em>A study planner and assignment tracker that shows you a crunch week before it hits.</em>
</p>

<p align="center">
  <a href="https://github.com/COMP4220-PROJECT-F26/git_happens/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/COMP4220-PROJECT-F26/git_happens/actions/workflows/ci.yml/badge.svg?branch=develop"></a>
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-orange">
  <img alt="Build: Maven" src="https://img.shields.io/badge/build-Maven-blue">
  <img alt="Tests: JUnit 4" src="https://img.shields.io/badge/tests-JUnit%204-green">
  <img alt="UI: Swing" src="https://img.shields.io/badge/UI-Swing-lightgrey">
</p>

Procrastinot is a desktop app for students. Add your courses, then add assignments with a due date and an estimated number of hours. The app sorts and filters your work by priority and due date, flags anything overdue, and shows how many hours are due on each day, so an overloaded day is visible early and not the night before.

Built for **COMP-4220** (University of Windsor, Fall 2026) as an Agile team project by the **Git Happens** team.

| | |
|---|---|
| Repository | https://github.com/COMP4220-PROJECT-F26/git_happens |
| Project board | https://github.com/orgs/COMP4220-PROJECT-F26/projects/11 |
| Current sprint | Sprint 2 (Nov 12 to Nov 18): Feature 1, courses and assignments |

## Contents

1. [Overview and main features](#1-overview-and-main-features)
2. [Prerequisites](#2-prerequisites)
3. [Configuration and data setup](#3-configuration-and-data-setup)
4. [How to build](#4-how-to-build)
5. [How to run](#5-how-to-run)
6. [How to run the tests](#6-how-to-run-the-tests)
7. [Repository and branches](#7-repository-and-branches)
8. [Project layout](#8-project-layout)
9. [Team](#9-team)

## 1. Overview and main features

The work is split into three features, one per sprint.

| Feature | Sprint | What it gives the student | Status |
|---|---|---|---|
| **F1** Courses and assignments | 2 | Add, edit and delete courses and assignments, see them in a table, save and load them | In progress |
| **F2** Deadlines and priority | 3 | Priority levels, sorting, overdue detection, a "due this week" filter | Planned |
| **F3** Workload and conflicts | 4 | Hours due per day, a warning when a day is overloaded | Planned |

Rules the app follows:

| Item | Rule |
|---|---|
| Course | Name of 1 to 60 characters. Code of 2 to 10 letters or digits, unique, stored in upper case |
| Assignment | Title of 1 to 100 characters. A due date (past dates are allowed). Estimated hours above 0 and at most 100 |
| Deleting a course | Also deletes that course's assignments |
| Failed edit | Leaves the saved item as it was |

What works today: the main window with a course list and an assignment table, and the assignment rules above (add, edit, delete and mark completed). Saving to a file, and adding and editing courses end to end, are still being built in Sprint 2.

## 2. Prerequisites

| Tool | Version |
|---|---|
| Java (JDK) | 17 |
| Apache Maven | 3.9 or newer |

Check with `java -version` and `mvn -version`.

## 3. Configuration and data setup

No database and no accounts are needed. Once saving is added (story S5), the app will keep its data in one local JSON file named `procrastinot-data.json`. Until then, data lives only while the app is open.

## 4. How to build

```bash
mvn -B verify
```

This compiles the code, runs the tests and produces a coverage report in `target/site/jacoco/index.html`.

## 5. How to run

After building:

```bash
java -cp target/classes procrastinot.gui.App
```

The window opens with a **Courses** panel on the left and an **assignment table** on the right.

## 6. How to run the tests

```bash
mvn test
```

Tests use **JUnit 4**. The business rules live in plain classes that do not open a window, so every rule can be tested directly. Tests are written first or alongside the code, and every pull request must pass them in CI.

| Test area | What it covers |
|---|---|
| Assignment add | Title, due date, hours and course checks, unique ids, listing by course |
| Assignment edit and delete | Edits that fail leave data unchanged, delete, mark completed |
| GUI logic | Table rows and the presenter that connects the window to the service |

## 7. Repository and branches

| Branch | Purpose |
|---|---|
| `main` | Stable, reviewed version for demonstration |
| `develop` | Integration branch for ongoing work |
| `feature/*` | New functionality |
| `bugfix/*` | Corrections to defects found in testing |
| `patch/*` | Small urgent corrections made from `main` |

Every change goes through an issue, a branch and a reviewed pull request into `develop`. A pull request needs one approval and a green CI check before it is merged. CI runs `mvn -B verify` on every push and pull request, and uploads the test and coverage reports as artifacts.

## 8. Project layout

```
src/main/java/procrastinot/
  model/     Course, Assignment
  logic/     PlannerService (the one entry point for the window), validation rules
  storage/   PlannerRepository (where data is kept)
  gui/       Swing window, panels and the table model
src/test/java/procrastinot/
             JUnit tests, plus an in memory repository used by the tests
```

The window only talks to `PlannerService`. Logic never reads today's date by itself, so date based rules in later sprints stay easy to test.

## 9. Team

| Name | GitHub | Role |
|---|---|---|
| Jainam Sheth | [@jainam124](https://github.com/jainam124) | Tech lead and backend |
| Aakanksha Mandal | [@Aakanksha-Mandal](https://github.com/Aakanksha-Mandal) | GUI and integration |
| Inderpreet Singh | [@Inderpreetsinghsaini](https://github.com/Inderpreetsinghsaini) | Persistence, QA and docs |
| Sunny Johnson | [@Sunnykumpati976](https://github.com/Sunnykumpati976) | Repository, CI and process |
