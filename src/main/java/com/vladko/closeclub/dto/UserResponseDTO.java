package com.vladko.closeclub.dto;

import java.util.List;

public record UserResponseDTO(
        Integer id,
        String name,
        List<QRCodeResponseDTO> keys
) {
}
