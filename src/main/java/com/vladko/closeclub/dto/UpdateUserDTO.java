package com.vladko.closeclub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserDTO(
        @NotBlank(message = "Имя не может быть пустым")
        @Size(max = 100, min = 2, message = "Имя должно содержать хотя бы 2 символа")
        String name
) {
}
