package com.vladko.closeclub.dto;

import java.util.List;

public record AllUsersResponseDTO(
        List<UserResponseDTO> users
) {
}
