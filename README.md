# Aula - Student Affairs Management System

A desktop application for a faculty office. It keeps students, departments, programmes, courses,
registrations, grades and attendance in plain text files and gives the registrar, the instructors and
the students their own screens.

Built with Java 17 and Swing. No database, no external libraries, no build tool beyond Ant.

## Run it

### NetBeans

1. File > Open Project, choose this folder (it is a Java SE Ant project).
2. Press Run (F6). The main class is `Main`.

### Command line

```
ant run
```

or build a jar and double click it:

```
ant clean dist
java -jar dist/Aula.jar
```

The application finds `data/` and `assets/` by walking up from the folder it was started in, so it runs
from the project folder, from `dist/` or from the jar. `-Dapp.home=/path/to/project` overrides the search.

Requires JDK 17 or newer. There is nothing to install and nothing to configure.

## Sign in

| Role | Username | Password |
| --- | --- | --- |
| Registrar (full administration) | `admin` | `admin123` |
| Instructor - Hala Mansour, CS102, CS201, CS301 | `h.mansour` | `teach123` |
| Instructor - Tarek Fahmy, IS101, IS201, IS401 | `t.fahmy` | `teach123` |
| Instructor - Nourhan Adel, AI201, AI301, CS402, AI402 | `n.adel` | `teach123` |
| Instructor - Omar Sherif, CS101, CS202, IS301, SE301, SE310, SE401 | `o.sherif` | `teach123` |
| Instructor - Karim Nabil, MA101, CS302, CS401 | `k.nabil` | `teach123` |
| Student - Omar Khaled, level 4 CS | `o.khaled` | `study123` |
| Student - Salma Nabil, level 4 AI | `s.nabil` | `study123` |
| Student - Mariam Hassan, level 1 CS | `m.hassan` | `study123` |

These accounts exist for demonstration. They are listed here and nowhere in the application.

## What each role can do

**Registrar** - overview with live counts and charts; add, edit and delete students; manage departments and
programmes; manage the course catalogue; register students in courses and drop them; open any student's
transcript and attendance record; run the three reports; edit their own profile.

**Instructor** - overview of their own teaching load; their course list; enter marks per student with the
total and letter grade updating as they type; mark attendance for a session and save it; look up student
records for their courses; run grade and attendance reports for the courses they teach.

**Student** - overview of their term; their registered courses; their transcript with GPA, credits earned
and attendance per course; their own profile.

Role checks live in the service layer (`service/Access.java`), not only in the screens, so a call made from
outside the intended screen is still refused.

## Business rules the application enforces

* A student cannot register twice for the same course in the same term.
* A student cannot register for a course whose capacity is already taken.
* A student cannot register for a course whose prerequisites are not passed.
* A student cannot register for a course above their level.
* A suspended or withdrawn student cannot register.
* Dropping a course frees the seat immediately.
* Marks are validated per component: midterm 0-30, coursework 0-20, final 0-50. Total 50 passes.
* Only the instructor assigned to a course can enter its marks or attendance.
* Editing a profile never changes the student or staff ID, and never changes the username.
* Passwords need at least 6 characters and the current password to change.

## Layout

```
build.xml                 Ant build (compile, jar, run, clean)
manifest.mf               Main-Class for the jar
nbproject/                NetBeans project metadata
assets/
  images/                 photographs, credited in assets/CREDITS.txt
  fonts/                  Space Grotesk, Inter, JetBrains Mono with their OFL licences
  CREDITS.txt             source, author and licence of every asset
data/                     the store: one pipe separated text file per entity
src/
  Main.java               entry point, loads the fonts and opens the sign in window
  model/                  Student, Department, Program, Instructor, Course, Registration, Grade, AttendanceRecord, User, enums
  repository/             one reader and writer per file, plus DataPaths and TxtStore
  service/                rules, role checks and calculations
  ui/                     theme, fonts, icons, cards, buttons, fields, tables, charts, toasts, modals
  gui/                    the screens
```

`data/` holds 34 students, 4 departments, 6 programmes, 5 instructors, 19 courses over two terms,
399 registrations, 314 grade records and attendance for a full term. It is plain text: delete a line to
remove a record, edit a line to change one. The application writes back in the same format.

## Notes

* The term shown everywhere is Fall 2026; Spring 2026 is the completed term used for transcripts.
* Currency is not used anywhere in this system.
* Fonts are loaded from `assets/fonts`; if that folder is missing the application falls back to the
  system fonts and still runs.
