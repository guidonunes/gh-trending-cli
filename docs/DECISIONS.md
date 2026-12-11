# Design decisions

These are initial choices for the first release. When a decision changes, record the reason, update the affected specification or architecture sections and note which earlier decision it replaces.

## 001 · Plain Java 21 and Maven

The CLI performs a short request and exits. com.guidonunes.trending.Main can assemble the few dependencies with ordinary constructors. This keeps object creation visible while learning Java. The project owns the wiring and lifecycle. Use Maven Wrapper for repeatable build commands after setup.

## 002 · Use Picocli, Java HttpClient and Jackson

Picocli handles option parsing and usage text. The JDK supplies the HTTP client. Jackson maps the JSON response to records. These boundaries let the developer trace each transformation separately. JUnit Jupiter and WireMock belong to the test classpath.

## 003 · Rank newly created repositories by total stars

GitHub can filter by creation time and sort the full matching set before pagination. Locally sorting a page selected by relevance could miss the most starred repositories. Preserve the server order. A change to ranking by stars gained would require a separate design for historical data.

## 004 · Use rolling UTC windows

A day spans the preceding 24 hours. A month and year follow calendar arithmetic, so the number of days varies. Read a single instant for all pages. Use a fixed clock in tests to make month-end behavior reproducible.

## 005 · Use anonymous search and bounded pagination

Public search keeps setup simple. The trade-off is the anonymous rate limit and GitHub's search result ceiling. Validate limits before the first request, fetch only necessary pages and explain failures. Do not retry indefinitely or request credentials.

## 006 · Distribute a JAR first

An executable JAR and a thin Ubuntu launcher support the desired command with a Java 21 runtime installed. A native binary can be evaluated later if startup time or runtime installation becomes a practical concern.
