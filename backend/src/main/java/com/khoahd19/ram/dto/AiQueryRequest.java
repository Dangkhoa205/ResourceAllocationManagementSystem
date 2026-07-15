package com.khoahd19.ram.dto;

import jakarta.validation.constraints.NotBlank;

public record AiQueryRequest(
        @NotBlank(message = "Query is required")
        String query
) {
}
