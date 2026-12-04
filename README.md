# Peer Tutoring Appointment System — COMP 371
COMP 371 project by Manmeet Singh. The application allows students to find tutors by approved subject, book and cancel sessions, and lets tutors record outcomes. The coordinator can update tutor profiles. The console uses sample identities rather than a login system.

## Setup
- JDK 21; verified on macOS using Homebrew OpenJDK **21.0.13.1**, Maven **3.10.2**, MongoDB Community **8.0.38** and VS Code. Confirm locally with `java -version`.
- Maven 3.9+ (macOS: `brew install maven`); MongoDB Community 7/8 or Atlas. Java driver 5.2.1, JUnit 5.11.3.

### Local MongoDB (macOS)
Install and start MongoDB using Homebrew:

```bash
brew tap mongodb/brew
brew install mongodb-community@8.0
brew services start mongodb-community@8.0
mongosh --eval 'db.runCommand({ping:1})'
```

If Homebrew reports an untrusted tap, run `brew trust --formula mongodb/brew/mongodb-community@8.0` and retry the installation. If it reports outdated Xcode Command Line Tools, update those tools through macOS Software Update first.

Alternatively, use `docker run --name peer-tutoring-mongo -p 127.0.0.1:27017:27017 -v peer-tutoring-data:/data/db -d mongo:7`. For an existing stopped container, use `docker start peer-tutoring-mongo`.

### MongoDB Atlas (alternative)
Create a database user with access to the project database and allow your client IP. Export your private connection URI in the terminal and never commit it to Git.

### Build and run
From the project root, run:

```bash
export MONGODB_URI='mongodb://localhost:27017'
export MONGODB_DATABASE='peer_tutoring'
mvn clean test
mvn exec:java
```
For Atlas replace the URI with your own connection string. No real credential is included. The application defaults to the local URI and database above. On startup it pings MongoDB and creates the unique partial index; errors are not silently converted into memory mode. To run without persistence: `mvn exec:java -Dexec.args=--memory`.

## Sample data and workflows
Startup inserts two sample tutors T1/T2 and six future slots starting at 10 a.m. Pacific the following day and over the following two days. Existing tutor changes and booking history are preserved. Repeated starts on the same day reuse slot IDs; older slots are kept but not shown in future search. Students S1/S2 are fixed sample identities. `COMP 371` is initially approved for both tutors. Search and copy a displayed slot ID; book as S1; try the same slot as S2 (rejection); review/cancel as S1; then book as S2. Update T1's name, approved subjects, active status; existing records remain visible, while inactive/unapproved tutors cannot accept new bookings. To demonstrate outcome recording without waiting, start with `mvn exec:java -Dexec.args=--demo-outcome` (optionally combine with `--memory`): this explicitly seeds one elapsed Booked demo session for T1/S1. Select menu 4 and record Completed or NoShow; repeat to observe rejection. Use a dedicated demo database if you want a clean fixture.

## Tests
`mvn test` runs the nine JUnit business-rule groups. To run real MongoDB persistence and concurrent-booking integration tests locally, use `RUN_MONGO_TESTS=true mvn test`. That test creates and deletes only its randomly named `tutoring_test_*` database; use a local server or an account with permission for that temporary database. Without the environment flag, the integration test is skipped. `bash scripts/check-offline.sh` compiles the dependency-free core and executes the same nine behaviour groups without Maven; add `--console` to launch the in-memory console.

## Persistence and boundaries
Collections: tutors, slots, appointments. Appointment documents preserve course, status and blocking flag. MongoDB enforces one non-cancelled booking per slot with a unique partial index on `slotId` for `blocking=true`; cancellation sets blocking=false in the same conditional replacement. Completed/NoShow still block their historical slot. Updates require current status Booked, so a second outcome cannot overwrite a terminal one. One console/service instance is the normal deployment; simultaneous booking attempts across instances are protected by the index, but cross-process tutor-profile changes and booking are not a single multi-document transaction. No login or external scheduling. Sample dates are dynamic; no real student data.

## Evidence and submission links
- Git repository URL: **https://github.com/manmeet-2508/Peer-Tutoring**
- Technical demonstration URL: **https://youtu.be/fQ6J11J0ThE**
- Verified local run (December 2, 2026): `RUN_MONGO_TESTS=true mvn clean test` — 10 tests, 0 failures, 0 errors, 0 skipped; BUILD SUCCESS. See `test-results.txt` for the supplied output.
- Manual console evidence: search, successful booking, occupied-slot rejection, invalid appointment ID rejection, cancellation and rebooking. See `manual-test-results.txt`.
- I completed manual testing for all five features, including tutor search, booking and cancellation, tutor profile updates and session outcomes. I also checked duplicate booking prevention, inactive tutor filtering, preservation of existing bookings, tutor reactivation, invalid status transitions and persistence after restarting the application. The saved console output and my summary of the additional checks are included in `manual-test-results.txt`. The SLF4J logging warning did not affect the test results.

## Supporting documents
The  Checkpoint 1, Checkpoint 2 and 3 records are in `supporting-documents/`. The final report and contribution declaration are in the project root.
