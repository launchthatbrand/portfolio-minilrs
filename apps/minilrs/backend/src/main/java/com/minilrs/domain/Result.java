package com.minilrs.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Result(
    Boolean completion,
    Boolean success,
    String response,
    JsonNode score) {}
