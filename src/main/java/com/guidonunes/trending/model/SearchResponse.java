package com.guidonunes.trending.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import java.util.List;

public record SearchResponse(
        @JsonProperty(required = true) long totalCount,
        @JsonProperty(required = true) boolean incompleteResults,
        @JsonProperty(required = true)
        @JsonSetter(nulls = Nulls.FAIL, contentNulls = Nulls.FAIL)
        List<Repository> items
) {
}