# Architecture

Use Java 21, Maven and plain Java objects. Add each class when the current lesson needs it. The planned base package is `com.guidonunes.trending` under `src/main/java`. Mirror that package under `src/test/java`.

## Follow one request

For `trending-repos --duration month --limit 20`, trace the following sequence.

1. **com.guidonunes.trending.Main** creates the clock, HTTP client, JSON mapper, service, formatter and command. It passes dependencies through constructors and forwards Picocli's exit code to the operating system.
2. **cli/TrendingCommand** uses Picocli to parse the duration and limit. It handles help and version locally. Valid searches go to the service.
3. **service/TrendingService** reads the injected UTC clock once. It asks **model/TimeRange** for the cutoff and requests up to 20 matching items from the client.
4. **client/GitHubClient** builds the encoded search URL and sends a GET request using Java HttpClient. Jackson maps the response into **model/SearchResponse** and **model/Repository** records.
5. **TrendingService** preserves GitHub's ranking, removes duplicate repository IDs across pages and applies the final limit.
6. **formatter/ConsoleFormatter** formats the ranked entries with optional bold repository names for terminal output. The command prints results to stdout or a concise error to stderr.

Keep network code in the client, selection rules in the service and printing in the CLI. Prefer a concrete class until a second implementation or test need justifies an interface.

## GitHub boundary

Use [repository search](https://docs.github.com/en/rest/search/search#search-repositories) and [repository search qualifiers](https://docs.github.com/en/search-github/searching-on-github/searching-for-repositories). Use the public API without a token. Configure a descriptive User-Agent, GitHub's JSON media type, connection timeout and request timeout.

| Request part | Value |
| --- | --- |
| Endpoint | `GET https://api.github.com/search/repositories` |
| Decoded q value | `is:public created:>=2026-02-28T12:00:00Z` for the example clock in the specification |
| Ordering | `sort=stars` and `order=desc` |
| Paging | Start at page 1. Keep `per_page=min(limit, 100)` constant across pages. |

Encode the query parameter value once. Inject the base URI so the same client can call a local WireMock server in tests.

Read `items`, `total_count` and `incomplete_results`. Map each item's `id`, `full_name`, `description`, `stargazers_count`, `language` and `html_url`. Ignore unrelated fields. Missing required data must produce a useful error.

Stop at the requested count, the end of available results or GitHub's search ceiling. Do not fetch a second page for the default ten results. An explicit incomplete response or failed page must surface as a failure. A changing live ranking can still shift between requests.

## Verification strategy

- Use JUnit with a fixed clock for date boundaries and deterministic examples.
- Exercise Picocli with captured output streams. Keep process termination in com.guidonunes.trending.Main so tests can inspect exit codes.
- Use WireMock for request matching, paging, failures and timeouts. Keep tests independent of the live GitHub API.
- Verify the packaged launcher separately from a directory outside the repository.
