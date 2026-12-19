package com.vladko.closeclub.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.UUID;

public record CheckInRequestDTO(
        @NotBlank(message = "QR-код обязателен")
        @UUID(message = "Некорректный формат QR-кода")
        String uuid
) {}
