package com.vladko.closeclub.dto;

import java.util.UUID;

public record UserWithQRResponseDTO(
        Integer id,
        String name,
        UUID qrCode
) {
}
