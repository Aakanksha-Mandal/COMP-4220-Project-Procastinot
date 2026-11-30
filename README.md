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
| Current sprint | Sprint 4 (Nov 26 to Nov 30): Feature 3, workload and conflicts |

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
| **F3** Workload and conflicts | 4 | Hours due per day, a warning when a day is overloaded | Done (Sprint 4) |

Rules the app follows:

| Item | Rule |
|---|---|
| Course | Name of 1 to 60 characters. Code of 2 to 10 letters or digits, unique, stored in upper case. In the Add and Edit course form you can type it with a dash or a space (COMP-4220 is saved as COMP4220) |
| Assignment | Title of 1 to 100 characters. A due date (past dates are allowed). Estimated hours above 0 and at most 100 |
| Deleting a course | Also deletes that course's assignments |
| Failed edit | Leaves the saved item as it was |
| Daily limit | 8 hours to start. A day is overloaded when its hours are above the limit, and exactly at the limit is fine. The limit can be set anywhere above 0 and up to 24 hours |

What works today:

- Add, edit and delete courses and assignments, and mark an assignment as done: click its circle in the Done column, press Space on the selected row, or right click and choose "Mark as done" (the same menu item marks it as not done again).
- Everything is saved to a file and is still there the next time the app opens.
- Give each assignment a priority (High, Medium or Low). New assignments start at Medium.
- Sort the table by due date, by priority or by course name.
- Overdue work is highlighted. An assignment is overdue when it is not completed and its due date has passed. Due today is not overdue.
- A "Due this week" switch shows only incomplete work due from today through the next 6 days, plus anything overdue.
- A **Day view** tab lists the next 14 days starting with today, with the hours due on each one, and marks a day that goes over the daily limit.
- The daily limit starts at 8 hours and you can change it. A day counts as overloaded only when it goes above the limit, so a day sitting exactly on 8 hours is fine.
- Saving an assignment that would push a day over the limit asks you to confirm first. The question only appears when the save actually adds hours to that day.
- A desktop-style window: a header with a tab switch, summary cards (Overdue, Due this week, Overloaded days), cards with soft shadows, coloured priority tags, a colour dot per course, and the bundled Inter font so it looks the same on every computer.
- Add and edit forms with a labelled field for each value, the error message under the field, Today / Tomorrow / +1 week buttons for the date, and a High / Medium / Low picker. Delete and warning questions use matching Yes / No windows (No is the default, Escape means No).
- The Day view has a 14-day chart with the daily limit line (click a bar to pick that day), and a - / + stepper for the limit.
- Keyboard and mouse shortcuts: double click or Enter edits, Delete removes (after a question), right click opens an Edit and Delete menu, and the menu bar has Cmd/Ctrl+N (add), Cmd/Ctrl+E (edit) and Cmd/Ctrl+1 and 2 (switch tab). On a Mac the menu is in the screen menu bar and the app shows its icon in the Dock.

All three features are now in the app.

## 2. Prerequisites

| Tool | Version |
|---|---|
| Java (JDK) | 17 |
| Apache Maven | 3.9 or newer |

Check with `java -version` and `mvn -version`.

## 3. Configuration and data setup

No database and no accounts are needed. The app keeps its data in one JSON file named `procrastinot-data.json`, created in the folder you start the app from. Delete the file to start with an empty planner.

A data file saved before Sprint 3 has no priorities. It still loads, and every assignment in it gets Medium. If the file is damaged, the app shows an error and leaves the file as it was.

The daily limit is not kept in the data file. Every time the app opens, the limit starts again at 8 hours.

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

The window opens with a **Courses** panel on the left and an **assignment table** on the right. Above the table are three summary cards, the **Sort by** drop-down and the **Due this week** switch. Add or edit an assignment to choose its priority.

The **Day view** tab (next to **Assignments** in the header) shows the next 14 days from today, a chart of the hours due, which days are overloaded, and a - / + stepper to change the daily limit. The window cannot be made smaller than 1160 by 760 pixels, so all 14 days stay visible. If you save an assignment that takes a day above the limit, the app asks you to confirm before it saves.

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
| Hours per day | Adding up hours by day, days with nothing due, the range the day view asks for |
| Overloaded days | Above the limit, exactly at the limit, rounding, and finding every overloaded day in date order |
| The save warning | When a warning is raised and when it is not, editing an existing assignment, and both answers to the question |
| Day view | The day rows, the day table model, and the presenter that fills the Day view tab |
| GUI logic | Table rows, the filter bar and the presenter that connects the window to the service, including the summary card numbers |
| Look and controls | The theme, the bundled font, and the drop-down, priority picker, stepper, chart and cards (drawn into an image, so no screen is needed) |
| Integration | F1 to F3 end to end through the service and the real JSON file, including a restart |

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
             AssignmentSorter, OverdueChecker, WeekFilter,
             WorkloadCalculator, ConflictDetector, OverloadWarning
  storage/   PlannerRepository, JsonFileRepository (the JSON file)
  gui/       Swing window, panels, filter bar, dialogs and the table model,
             DayViewPanel, DayViewPresenter, DayTableModel, DayRow,
             Theme and the drawn controls (Card, DropdownField, ToggleSwitch, Stepper,
             PrioritySelector, StyledTextField, StyledButton, WorkloadChart, Icons, Dialogs)
src/main/resources/fonts/
             Inter font (Regular and Bold) and its license (SIL Open Font License 1.1)
src/test/java/procrastinot/
             JUnit tests, plus an in memory repository used by the tests
```

The window only talks to `PlannerService`. The look (colours, fonts, controls) lives in the `gui` package only and holds no rules. Logic never reads today's date by itself. `PlannerService` is given a clock, and that clock decides what "today" means for overdue work, for "due this week" and for the range of days the Day view shows. `OverdueChecker` and `WeekFilter` are handed the same clock, so the tests can fix "today" to any date.

## 9. Team

| Name | GitHub | Role |
|---|---|---|
| Jainam Sheth | [@jainam124](https://github.com/jainam124) | Tech lead and backend |
| Aakanksha Mandal | [@Aakanksha-Mandal](https://github.com/Aakanksha-Mandal) | GUI and integration |
| Inderpreet Singh | [@Inderpreetsinghsaini](https://github.com/Inderpreetsinghsaini) | Persistence, QA and docs |
| Sunny Johnson | [@Sunnykumpati976](https://github.com/Sunnykumpati976) | Repository, CI and process |
