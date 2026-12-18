package com.vladko.closeclub.service;

import com.vladko.closeclub.dto.QRCodeResponseDTO;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.entity.UserAccessKey;
import com.vladko.closeclub.repository.UserAccessKeyRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class UserAccessKeyService {
    private final UserAccessKeyRepository userAccessKeyRepository;

    public UserAccessKeyService(UserAccessKeyRepository userAccessKeyRepository) {
        this.userAccessKeyRepository = userAccessKeyRepository;
    }

    @Transactional
    public QRCodeResponseDTO createQrCode(User user) {
        UserAccessKey qrCode = UserAccessKey.builder().id(UUID.randomUUID()).idUser(user).isActive(true).createdAt(OffsetDateTime.now()).build();
        UserAccessKey createQrCode = userAccessKeyRepository.save(qrCode);
        return keyToResponseDTO(createQrCode);
    }

    public static QRCodeResponseDTO keyToResponseDTO(UserAccessKey key) {
        return new QRCodeResponseDTO(key.getId(), key.getIsActive(), key.getCreatedAt());
    }
}
