package com.vladko.closeclub.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.hibernate.validator.constraints.UUID;

import java.time.OffsetDateTime;


public record UpdateUserAccessKeyDTO(
        @NotBlank(message = "UUID обязателен")
        @UUID(message = "Некорректный формат UUID")
        String uuid,

        @NotNull
        Boolean isActive,

        @NotNull
        @PastOrPresent(message = "Дата создания не может быть в будущем")
        OffsetDateTime createdAt
) {
}
