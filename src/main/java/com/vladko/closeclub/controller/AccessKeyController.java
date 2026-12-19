package com.vladko.closeclub.controller;

import com.vladko.closeclub.dto.QRCodeResponseDTO;
import com.vladko.closeclub.dto.UpdateUserAccessKeyDTO;
import com.vladko.closeclub.service.UserAccessKeyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("api/users")
public class AccessKeyController {
    private final UserAccessKeyService service;

    public AccessKeyController(UserAccessKeyService service) {
        this.service = service;
    }

    @GetMapping("/{id}/keys")
    public QRCodeResponseDTO getActiveQrCodeUser(@PathVariable Integer id) {
        return service.getActiveQrCode(id);
    }

    @PostMapping("/{id}/keys")
    public ResponseEntity<QRCodeResponseDTO> createNewQrCodeForUser(@PathVariable Integer id) {
        QRCodeResponseDTO body = service.createNewCode(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PutMapping("/keys/{uuid}")
    public QRCodeResponseDTO updateActiveQrCodeUser(
            @Valid @RequestBody UpdateUserAccessKeyDTO updateKey, @PathVariable UUID uuid) {
        return service.updateUserQrCode(updateKey, uuid);
    }

    @DeleteMapping("/keys/{uuid}")
    public ResponseEntity<Void> deleteQrCodeById(@PathVariable UUID uuid) {
        service.deleteQrCode(uuid);
        return ResponseEntity.noContent().build();
    }
}
