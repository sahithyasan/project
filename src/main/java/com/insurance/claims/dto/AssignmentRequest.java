package com.insurance.claims.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssignmentRequest(
        @NotBlank @Size(max = 120) String staffName
) {
}
