GitHub Trending CLI
Which public repositories created this week have the most stars? trending-repos is a Java 21 CLI for exploring that question over a day, week, month, or year. The time window applies to the repository’s creation date. Ranking uses its current star count.

In development · The CLI validates your options and prints the selected values. GitHub REST API integration and ranked results are [planned](docs/ROADMAP.md).
Run from source
With JDK 21 installed, run these commands from the repository root.
./mvnw clean verify
./mvnw exec:java -Dexec.mainClass=com.guidonunes.trending.Main -Dexec.args="--duration month --limit 20"
The CLI prints duration=month, limit=20.
Option	Accepted values	Default
--duration	day, week, month, year	week
--limit	1–1,000	10


Use --help or --version in place of the example arguments.
