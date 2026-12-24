package com.vladko.closeclub.dto;

import java.util.UUID;

public record CheckInResponseDTO(
        String userName,
        UUID newQrUuid
) {}