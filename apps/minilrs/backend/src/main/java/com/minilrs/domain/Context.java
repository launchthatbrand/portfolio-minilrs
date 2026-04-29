package com.minilrs.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Context(
    UUID registration,
    JsonNode instructor,
    JsonNode contextActivities) {}
