package com.insurance.claims.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdditionalInformationRequest(
        @NotBlank @Size(max = 4000) String information
) {
}
