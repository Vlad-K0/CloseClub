package com.vladko.closeclub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserDTO(
        @NotBlank
        @Size(max = 100, min = 2)
        String name
) {
}
