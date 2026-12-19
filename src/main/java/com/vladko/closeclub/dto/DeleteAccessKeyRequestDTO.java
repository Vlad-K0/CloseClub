package com.vladko.closeclub.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.UUID;

public record DeleteAccessKeyRequestDTO(
        @NotBlank(message = "UUID обязателен")
        @UUID(message = "Некорректный формат UUID")
        String uuid
) {
}
