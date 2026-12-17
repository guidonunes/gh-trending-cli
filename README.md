# GitHub Trending CLI

Which public repositories created this week have the most stars? `trending-repos`
is a Java 21 CLI for exploring that question over a day, week, month, or year.
The time window applies to the repository’s creation date. Ranking uses its
current star count.

## Prerequisites

- Ubuntu
- JDK 21 with `java` and `javac` on your `PATH`
- Internet access for the build and live GitHub searches

The Maven Wrapper downloads Maven on the first build. Public repository searches
work without a GitHub token.

## Build and install

From the repository root, run:

```sh
./mvnw clean verify

install -D -m 644 target/trending-repos-0.1.0-SNAPSHOT-all.jar \
  "$HOME/.local/share/trending-repos/trending-repos.jar"

install -D -m 755 scripts/trending-repos \
  "$HOME/.local/bin/trending-repos"
```

If `~/.local/bin` is missing from your `PATH`, add it in your current terminal:

```sh
export PATH="$HOME/.local/bin:$PATH"
```

Add that line to your shell’s startup file to keep it for future terminals.

## Usage

The launcher works from any directory. Try these commands:

```sh
trending-repos --help
trending-repos --version
trending-repos --duration month --limit 20
```

| Option | Accepted values | Default |
| --- | --- | --- |
| `--duration` | `day`, `week`, `month`, `year` | `week` |
| `--limit` | `1` through `1000` | `10` |

The month example requests up to 20 repositories, ordered from most to fewest
stars.

## Troubleshooting

- **Command not found** — Add `~/.local/bin` to your `PATH` as shown above, or
  run `"$HOME/.local/bin/trending-repos" --help`.
- **Unable to access jarfile** — Run the build and install commands again from
  the repository root.
- **Java version error** — Run `java -version` and check that your shell is
  using Java 21.
- **GitHub search rate limit reached** — Follow the retry guidance printed by
  the CLI.

## Remove

This command removes the launcher and its installed JAR.

```sh
rm -f -- "$HOME/.local/bin/trending-repos" \
  "$HOME/.local/share/trending-repos/trending-repos.jar"
```
