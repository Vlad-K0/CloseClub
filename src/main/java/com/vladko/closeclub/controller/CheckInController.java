package com.vladko.closeclub.controller;

import com.vladko.closeclub.dto.CheckInRequestDTO;
import com.vladko.closeclub.dto.CheckInResponseDTO;
import com.vladko.closeclub.dto.ErrorResponse;
import com.vladko.closeclub.exception.UserAccessDeniedException;
import com.vladko.closeclub.service.UserAccessKeyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("api/users/check-in")
public class CheckInController {
    private final UserAccessKeyService service;

    public CheckInController(UserAccessKeyService service) {
        this.service = service;
    }


    @PostMapping
    public CheckInResponseDTO checkIn(@Valid @RequestBody CheckInRequestDTO request) {
        return service.checkIn(UUID.fromString(request.uuid()));
    }

    @ExceptionHandler(UserAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> userAccessDenied(UserAccessDeniedException ex) {
        ErrorResponse body = new ErrorResponse(ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }
}
