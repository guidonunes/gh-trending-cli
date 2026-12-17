package com.guidonunes.trending.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

public record Repository(
        @JsonProperty(required = true) long id,
        @JsonProperty(required = true)
        @JsonSetter(nulls = Nulls.FAIL)
        String fullName,
        String description,
        @JsonProperty(required = true) int stargazersCount,
        String language,
        @JsonProperty(required = true)
        @JsonSetter(nulls = Nulls.FAIL)
        String htmlUrl
) {
}