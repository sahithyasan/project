package com.insurance.claims.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InformationRequest(
        @NotBlank @Size(max = 2000) String message
) {
}
