# CLI specification

## What counts as trending?

Find public GitHub repositories created within a selected window and rank them by their **current total stars**, highest first. A five-year-old repository that earned 2,000 stars yesterday is outside the day window. A repository created yesterday with 25 stars can qualify if it is less than 24 hours old.

This definition supports a single repository search for the default request. Measuring star growth on older projects would require historical data.

## Command contract

```text
trending-repos [--duration day|week|month|year] [--limit N]
trending-repos --help
trending-repos --version
```

With no arguments in an interactive terminal, prompt for the time window and
limit. An empty answer selects the default, and end of input cancels the search.
With no console and no arguments, use the defaults directly.

| Option | Default | Behavior |
| --- | --- | --- |
| `--duration` | `week` | Accept the four names above, case-insensitively. |
| `--limit` | `10` | Accept a positive integer. Return at most that many results, fetching additional pages as needed within GitHub's search ceiling of 1,000. Explain the ceiling if the request exceeds it. |
| `--help` | Off | Print usage, valid values, defaults and an example locally. |
| `--version` | Off | Print the application version locally. |

Reject unknown flags, missing values, invalid durations and out-of-range limits before making a request. Give the offending option and a valid example.

## Time windows

Read the clock once per invocation in UTC. Include repositories created at or after the cutoff. Subtract one day, one week, one calendar month or one calendar year from the current UTC date-time. Use whole seconds when building the query. Reuse the cutoff across pages.

For a clock fixed at `2026-03-31T12:00:00Z`, the week cutoff is `2026-03-24T12:00:00Z` and the month cutoff is `2026-02-28T12:00:00Z`.

## Output

Show a short heading with the selected period, then one ranked entry per result. Include the owner and name, star count, main language, description and clickable URL. Keep the output readable in a narrow terminal. Bold repository names in an interactive terminal and use plain text for redirected output. Collapse line breaks in descriptions and strip terminal control characters from remote text.

Illustrative output for a fictional repository follows.

```text
New GitHub repositories · Last week · 1 result

1. example/quiet-cli    428 stars    Java
   A compact terminal reader for build logs.
   https://github.com/example/quiet-cli
```

Use “Unknown” for a missing language and “No description provided” for a missing or blank description. If fewer results exist than requested, display those available. An empty search is successful.

## Exit behavior

| Code | Meaning | Example |
| --- | --- | --- |
| 0 | Success on standard output | Results, no matches, help or version |
| 1 | Runtime failure on standard error | Timeout, unreachable host, API refusal, invalid JSON or incomplete search |
| 2 | Usage error on standard error | `--duration yesterday` or `--limit 0` |

Give an actionable next step when possible. Avoid raw response bodies, stack traces and guesses about retry times. Never silently present a partial ranking as complete.

## Scope

The first release needs installation instructions and a working launcher. Optional future work includes language filters, JSON output, caching, authentication, historical star tracking and native binaries.
