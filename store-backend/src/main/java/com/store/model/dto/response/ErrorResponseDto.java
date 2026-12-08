package com.store.model.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ErrorResponseDto (
    int status,
    String error,
    Map<String, List<String>> validationErrors,
    LocalDateTime timestamp   
) {}