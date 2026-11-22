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
| Current sprint | Sprint 3 (Nov 19 to Nov 25): Feature 2, deadlines and priority |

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
| **F1** Courses and assignments | 2 | Add, edit and delete courses and assignments, see them in a table, save and load them | Done (Sprint 2) |
| **F2** Deadlines and priority | 3 | Priority levels, sorting, overdue detection, a "due this week" filter | Done (Sprint 3) |
| **F3** Workload and conflicts | 4 | Hours due per day, a warning when a day is overloaded | Planned |

Rules the app follows:

| Item | Rule |
|---|---|
| Course | Name of 1 to 60 characters. Code of 2 to 10 letters or digits, unique, stored in upper case |
| Assignment | Title of 1 to 100 characters. A due date (past dates are allowed). Estimated hours above 0 and at most 100 |
| Deleting a course | Also deletes that course's assignments |
| Failed edit | Leaves the saved item as it was |

What works today:

- Add, edit and delete courses and assignments, and mark an assignment completed.
- Everything is saved to a file and is still there the next time the app opens.
- Give each assignment a priority (High, Medium or Low). New assignments start at Medium.
- Sort the table by due date, by priority or by course name.
- Overdue work is highlighted. An assignment is overdue when it is not completed and its due date has passed. Due today is not overdue.
- A "Due this week" tick box shows only incomplete work due from today through the next 6 days, plus anything overdue.

Hours per day and the overloaded day warning (F3) are planned for Sprint 4.

## 2. Prerequisites

| Tool | Version |
|---|---|
| Java (JDK) | 17 |
| Apache Maven | 3.9 or newer |

Check with `java -version` and `mvn -version`.

## 3. Configuration and data setup

No database and no accounts are needed. The app keeps its data in one JSON file named `procrastinot-data.json`, created in the folder you start the app from. Delete the file to start with an empty planner.

A data file saved before Sprint 3 has no priorities. It still loads, and every assignment in it gets Medium. If the file is damaged, the app shows an error and leaves the file as it was.

## 4. How to build

```bash
mvn -B verify
```

This compiles the code, runs the tests and produces a coverage report in `target/site/jacoco/index.html`.

## 5. How to run

From the project folder:

```bash
mvn -q compile exec:java -Dexec.mainClass=procrastinot.gui.App
```

Maven puts the Gson library on the classpath for you. Running `java -cp target/classes procrastinot.gui.App` on its own does not work, because Gson is missing from that classpath.

The window opens with a **Courses** panel on the left and an **assignment table** on the right. Above the table are the sort control and the **Due this week** tick box. Add or edit an assignment to choose its priority.

## 6. How to run the tests

```bash
mvn test
```

Tests use **JUnit 4**. The business rules live in plain classes that do not open a window, so every rule can be tested directly. Tests are written first or alongside the code, and every pull request must pass them in CI.

| Test area | What it covers |
|---|---|
| Assignment add | Title, due date, hours and course checks, unique ids, listing by course |
| Assignment edit and delete | Edits that fail leave data unchanged, delete, mark completed |
| Courses | Add, edit and delete, validation, deleting a course removes its assignments |
| Storage | Saving and loading the JSON file, empty or damaged files, old files without a priority |
| Priority, sorting, overdue, due this week | Each rule on its own, with a fixed clock for the date rules |
| GUI logic | Table rows, the filter bar and the presenter that connects the window to the service |
| Integration | F1 and F2 end to end through the service and the real JSON file, including a restart |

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
  model/     Course, Assignment, Priority
  logic/     PlannerService (the one entry point for the window), validation rules,
             AssignmentSorter, OverdueChecker, WeekFilter
  storage/   PlannerRepository, JsonFileRepository (the JSON file)
  gui/       Swing window, panels, filter bar, dialog and the table model
src/test/java/procrastinot/
             JUnit tests, plus an in memory repository used by the tests
```

The window only talks to `PlannerService`. Logic never reads today's date by itself. OverdueChecker and WeekFilter are given a clock, so the tests can fix "today" to any date.

## 9. Team

| Name | GitHub | Role |
|---|---|---|
| Jainam Sheth | [@jainam124](https://github.com/jainam124) | Tech lead and backend |
| Aakanksha Mandal | [@Aakanksha-Mandal](https://github.com/Aakanksha-Mandal) | GUI and integration |
| Inderpreet Singh | [@Inderpreetsinghsaini](https://github.com/Inderpreetsinghsaini) | Persistence, QA and docs |
| Sunny Johnson | [@Sunnykumpati976](https://github.com/Sunnykumpati976) | Repository, CI and process |
