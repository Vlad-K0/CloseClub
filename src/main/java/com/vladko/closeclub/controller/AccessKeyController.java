package com.vladko.closeclub.controller;

import com.vladko.closeclub.dto.DeleteAccessKeyRequestDTO;
import com.vladko.closeclub.dto.QRCodeResponseDTO;
import com.vladko.closeclub.dto.UpdateUserAccessKeyDTO;
import com.vladko.closeclub.service.UserAccessKeyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/users/keys")
public class AccessKeyController {
    private final UserAccessKeyService service;

    public AccessKeyController(UserAccessKeyService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public QRCodeResponseDTO getActiveQrCodeUser(@PathVariable Integer id){
        return service.getActiveQrCode(id);
    }

    @PutMapping
    public QRCodeResponseDTO updateActiveQrCodeUser(@Valid @RequestBody UpdateUserAccessKeyDTO updateKey){
        return service.updateUserQrCode(updateKey);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteQrCodeById(@Valid @RequestBody DeleteAccessKeyRequestDTO request){
        service.deleteQrCode(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}")
    public ResponseEntity<QRCodeResponseDTO> createNewQrCodeForUser(@PathVariable Integer id){
        QRCodeResponseDTO body = service.createNewCode(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }
}
