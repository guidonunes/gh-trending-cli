# Implementation roadmap

Start at **1.1**. Each checkbox is a separate lesson. Tick it after you apply the change and check the result. A phase is complete when its acceptance criteria hold. Ask for the next phase when you are ready.

## Phase 1 — Project initialization

**Goal** · Run a small Java program and understand how Maven builds it.

- [ ] 1.1 Check the repository root, `java -version`, `javac -version` and `mvn -version`. Confirm Maven uses JDK 21. Resolve missing tools before moving on.
- [x] 1.2 Create a minimal `pom.xml` with Java release 21, UTF-8 and artifact ID `trending-repos`. Explain the Maven coordinates.
- [x] 1.3 Generate the Maven Wrapper and check `./mvnw -version`. Distinguish wrapper files from generated build output in `.gitignore`.
- [x] 1.4 Create `src/main/java/com/guidonunes/trending/Main.java`. Compile and run a minimal entry point from the terminal.
- [ ] 1.5 Add JUnit Jupiter and configure test discovery. Write and run a smoke test for the startup behavior.

**Acceptance** · The developer can run com.guidonunes.trending.Main from the command line. `./mvnw clean verify` passes with at least one discovered test. No GitHub request is made.

## Phase 2 — Command-line arguments

**Goal** · Follow an argument from the shell into a typed Java value.

- [x] 2.1 Add Picocli and explain how Maven resolves the dependency.
- [x] 2.2 Create `TrendingCommand`, connect com.guidonunes.trending.Main and expose local help and version output.
- [x] 2.3 Introduce the four `TimeRange` enum values and configure case-insensitive parsing with a week default.
- [x] 2.4 Parse `--limit` with a default of 10. Validate the range from 1 to 1,000. Temporarily echo the parsed options for verification.
- [ ] 2.5 Replace the startup smoke test as needed. Test defaults, explicit options, unknown flags, missing values and invalid input using captured output.

**Acceptance** · No arguments produce week and 10. The example request produces month and 20. Invalid input exits with code 2. Help and version exit with code 0. All checks run offline.

## Phase 3 — Domain models and time windows

**Goal** · Predict the cutoff before running a test.

- [ ] 3.1 Model a repository with a Java record. Explain identifiers, nullable fields and numeric types.
- [ ] 3.2 Add cutoff calculation to the existing `TimeRange` enum using a supplied UTC time.
- [ ] 3.3 Test all four durations, a month-end boundary and a leap day with fixed dates.

**Acceptance** · The examples in [the specification](PROJECT.md) pass. Subtracting a year from February 29, 2024 yields February 28, 2023 at the same UTC time. No test relies on today's date.

## Phase 4 — GitHub API integration

**Goal** · Trace a single HTTP request from a URL to a Java record.

- [ ] 4.1 Add Jackson. Map a small local JSON fixture to `SearchResponse` and repository records.
- [ ] 4.2 Build the search URI with an injectable base URI, encoded cutoff, ranking and paging parameters.
- [ ] 4.3 Configure Java HttpClient, headers and timeouts. Fetch one page and check the HTTP status before parsing.
- [ ] 4.4 Add WireMock and test the full client against a local response. Inspect the received query and headers.

**Acceptance** · A mock response produces correctly mapped records, including null optional fields. The test verifies the decoded query, descending star order and page size. No token or live API is needed.

## Phase 5 — Application flow and ranking

**Goal** · Connect the command to real search behavior and explain which component owns each decision.

- [ ] 5.1 Build `TrendingService` with an injected clock and client. Calculate the cutoff once.
- [ ] 5.2 Support multiple pages, a stable page size, duplicate IDs, final trimming and early termination.
- [ ] 5.3 Wire the service in com.guidonunes.trending.Main. Replace the temporary argument echo with a basic list of returned repository names.
- [ ] 5.4 Test an empty result, fewer results than requested and a 101-item request using local fixtures.

**Acceptance** · A request for 101 unique results uses pages 1 and 2 with size 100 when each page is full. The service returns exactly 101 records in server order. The default request uses one page.

## Phase 6 — Terminal presentation

**Goal** · Make the results readable without mixing formatting and networking.

- [ ] 6.1 Write `ConsoleFormatter` for a single ranked entry with all required fields.
- [ ] 6.2 Add a heading, empty state, missing-field fallbacks and safe handling of long or multiline descriptions.
- [ ] 6.3 Connect the formatter to the command. Test output using local records and captured streams.

**Acceptance** · Compare with [the output example](PROJECT.md). Descriptions cannot inject terminal controls. Empty results exit successfully. Formatting requires no network access.

## Phase 7 — Error handling

**Goal** · Turn failures into messages that tell the user what to do next.

- [ ] 7.1 Distinguish rate limits from other 403 responses. Handle 429, invalid queries and server errors. Use available retry headers when appropriate.
- [ ] 7.2 Handle connection failures, timeouts and interruption. Preserve the thread interrupt flag.
- [ ] 7.3 Reject malformed responses, missing required fields and incomplete searches. Handle a failed second page.
- [ ] 7.4 Map failures to stderr and exit codes. Test each failure category with deterministic fixtures.

**Acceptance** · API failures exit with 1 and usage errors with 2. No stack trace or partial success appears. A rate-limit message gives accurate guidance without inventing a delay.

## Phase 8 — Continuous integration

**Goal** · Make a clean checkout reproducible.

- [ ] 8.1 Run `./mvnw clean verify` locally and inspect the test counts.
- [ ] 8.2 Prepare a GitHub Actions workflow for pushes and pull requests using JDK 21 and the Maven Wrapper.
- [ ] 8.3 Review wrapper permissions and workflow logs after the developer publishes the branch. Keep remote verification pending until a run is observed.

**Acceptance** · Local verification passes. A clean CI run reports passing tests without GitHub search credentials. Publication remains the developer's choice.

## Phase 9 — Packaging and installation

**Goal** · Run the CLI from outside the source tree.

- [ ] 9.1 Package an executable JAR with its runtime dependencies and verify `java -jar` with `--help`.
- [ ] 9.2 Create a Linux launcher named `trending-repos` and install it under `~/.local/bin`. Resolve the JAR independently of the working directory.
- [ ] 9.3 Test help, invalid input and the sample month request from another directory. Keep the live request separate from automated tests.
- [ ] 9.4 Replace the planning status in the README with verified prerequisites, build, install, usage, troubleshooting and removal instructions. Prepare release notes.

**Acceptance** · A user following the README can install and run the launcher on Ubuntu. The sample command displays up to 20 ranked results or a clear API error. Publishing a release is a separate decision.
