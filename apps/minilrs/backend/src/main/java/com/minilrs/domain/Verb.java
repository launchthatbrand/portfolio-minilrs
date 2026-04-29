package com.minilrs.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Verb(
    String id,
    Map<String, String> display) {}
