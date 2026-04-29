package com.minilrs.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Statement(
    UUID id,
    Actor actor,
    Verb verb,
    XApiObject object,
    Result result,
    Context context,
    OffsetDateTime timestamp,
    OffsetDateTime stored) {}
