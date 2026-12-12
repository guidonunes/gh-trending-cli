package com.guidonunes.trending.model;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class SearchResponseTest {

    @Test
    void mapsGitHubSearchResponse() throws IOException {
        JsonMapper mapper = JsonMapper.builder()
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();

        Repository repository = new Repository(
                3_000_000_001L, "example/quiet-cli", null, 428, null,
                "https://github.com/example/quiet-cli"
        );
        SearchResponse expected = new SearchResponse(1, true, List.of(repository));

        try (InputStream json = getClass().getResourceAsStream("/fixtures/github-search.json")) {
            assertNotNull(json, "Missing GitHub search fixture");
            assertEquals(expected, mapper.readValue(json, SearchResponse.class));

        }
    }
}
