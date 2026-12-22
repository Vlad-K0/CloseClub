package com.vladko.closeclub.controller;

import com.vladko.closeclub.dto.CheckInRequestDTO;
import com.vladko.closeclub.dto.CheckInResponseDTO;
import com.vladko.closeclub.service.UserAccessKeyService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/users/check-in")
public class CheckInController {
    private final UserAccessKeyService service;

    public CheckInController(UserAccessKeyService service) {
        this.service = service;
    }

    @PostMapping
    public CheckInResponseDTO checkIn(@Valid @RequestBody CheckInRequestDTO request) {
        return service.checkIn(UUID.fromString(request.uuid()));
    }

}
