package com.vladko.closeclub.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.OffsetDateTime;

public record UpdateUserAccessKeyDTO(
        @NotNull(message = "Время должно быть указано")
        @PastOrPresent(message = "Дата создания не может быть в будущем")
        OffsetDateTime createdAt
) {
}
