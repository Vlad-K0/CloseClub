package com.vladko.closeclub.service;

import com.vladko.closeclub.dto.CheckInResponseDTO;
import com.vladko.closeclub.dto.DeleteAccessKeyRequestDTO;
import com.vladko.closeclub.dto.QRCodeResponseDTO;
import com.vladko.closeclub.dto.UpdateUserAccessKeyDTO;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.entity.UserAccessKey;
import com.vladko.closeclub.exception.NotFoundException;
import com.vladko.closeclub.exception.UserAccessDeniedException;
import com.vladko.closeclub.repository.UserAccessKeyRepository;
import com.vladko.closeclub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserAccessKeyService {
    private final UserAccessKeyRepository userAccessKeyRepository;
    private final UserRepository userRepository;

    public UserAccessKeyService(UserAccessKeyRepository userAccessKeyRepository,
                                UserRepository userRepository) {
        this.userAccessKeyRepository = userAccessKeyRepository;
        this.userRepository = userRepository;
    }

    public QRCodeResponseDTO issueQrCode(User user) {
        List<UserAccessKey> activeKeys = userAccessKeyRepository.getUserActiveKeys(user.getId());
        activeKeys.forEach(key -> key.setIsActive(false));

        UserAccessKey newQrCode = UserAccessKey.builder()
                .id(UUID.randomUUID())
                .idUser(user)
                .isActive(true)
                .createdAt(OffsetDateTime.now())
                .build();

        UserAccessKey savedQrCode = userAccessKeyRepository.save(newQrCode);

        return keyToResponseDTO(savedQrCode);
    }

    public static QRCodeResponseDTO keyToResponseDTO(UserAccessKey key) {
        return new QRCodeResponseDTO(key.getId(), key.getIsActive(), key.getCreatedAt());
    }

    @Transactional
    public QRCodeResponseDTO createNewCode(Integer id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("Пользователя с id: " + id + " не нашлось"));
        return issueQrCode(user);
    }

    @Transactional
    public QRCodeResponseDTO getActiveQrCode(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("Пользователя с id: " + id + " не нашлось");
        }

        List<UserAccessKey> activeKeys = userAccessKeyRepository.getUserActiveKeys(id);

        if (activeKeys.isEmpty()) {
            throw new NotFoundException("Активного ключа у пользователя с id: " + id + " не нашлось");
        }

        UserAccessKey latestKey = activeKeys.get(0);

        for (int i = 1; i < activeKeys.size(); i++) {
            activeKeys.get(i).setIsActive(false);
        }

        return keyToResponseDTO(latestKey);
    }

    @Transactional
    public QRCodeResponseDTO updateUserQrCode(UpdateUserAccessKeyDTO updateKey) {
        UserAccessKey targetKey = userAccessKeyRepository.findById(UUID.fromString(updateKey.uuid()))
                .orElseThrow(() -> new NotFoundException("Ключа с таким UUID: " + updateKey.uuid() + " не нашлось"));

        targetKey.setIsActive(updateKey.isActive());
        targetKey.setCreatedAt(updateKey.createdAt());

        return keyToResponseDTO(targetKey);
    }

    @Transactional
    public CheckInResponseDTO checkIn(UUID uuid) {
        UserAccessKey targetKey = userAccessKeyRepository.findById(uuid)
                .orElseThrow(() -> new NotFoundException("Ключа с таким UUID: " + uuid + " не нашлось"));
        if (!targetKey.getIsActive()){
            throw new UserAccessDeniedException("Доступ для QR кода: " + uuid + " запрещен");
        }
        User user = targetKey.getIdUser();
        QRCodeResponseDTO newCode = issueQrCode(user);
        return new CheckInResponseDTO(user.getName(), newCode.qrcode());
    }

    @Transactional
    public void deleteQrCode(DeleteAccessKeyRequestDTO request) {
        UUID id = UUID.fromString(request.uuid());
        if(!userAccessKeyRepository.existsById(id)){
            throw new NotFoundException("Ключа с таким UUID: " + request.uuid() + " не нашлось");
        }
        userAccessKeyRepository.deleteById(id);
    }
}
