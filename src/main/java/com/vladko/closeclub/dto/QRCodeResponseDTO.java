package com.vladko.closeclub.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record QRCodeResponseDTO(
        UUID qrcode,
        Boolean active,
        OffsetDateTime createdAt
) {
}
