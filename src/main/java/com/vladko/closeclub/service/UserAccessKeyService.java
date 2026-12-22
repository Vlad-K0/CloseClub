package com.vladko.closeclub.service;

import com.vladko.closeclub.dto.CheckInResponseDTO;
import com.vladko.closeclub.dto.QRCodeResponseDTO;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.entity.UserAccessKey;
import com.vladko.closeclub.exception.NotFoundException;
import com.vladko.closeclub.exception.UserAccessDeniedException;
import com.vladko.closeclub.mapper.UserAccessKeyMapper;
import com.vladko.closeclub.repository.UserAccessKeyRepository;
import com.vladko.closeclub.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccessKeyService {
    private final UserAccessKeyRepository userAccessKeyRepository;
    private final UserRepository userRepository;
    private final UserAccessKeyMapper userAccessKeyMapper;

    public UserAccessKeyService(UserAccessKeyRepository userAccessKeyRepository,
                                UserRepository userRepository, UserAccessKeyMapper userAccessKeyMapper) {
        this.userAccessKeyRepository = userAccessKeyRepository;
        this.userRepository = userRepository;
        this.userAccessKeyMapper = userAccessKeyMapper;
    }

    @Transactional
    public QRCodeResponseDTO issueQrCode(User user) {
        List<UserAccessKey> activeKeys = userAccessKeyRepository.getUserActiveKeys(user.getId());
        activeKeys.forEach(key -> key.setIsActive(false));

        UserAccessKey newQrCode = UserAccessKey.builder()
                .id(UUID.randomUUID())
                .user(user)
                .isActive(true)
                .build();

        UserAccessKey savedQrCode = userAccessKeyRepository.save(newQrCode);

        return userAccessKeyMapper.toDto(savedQrCode);
    }

    @Transactional
    public QRCodeResponseDTO createNewCode(Integer id) {
        User user =
                userRepository.findById(id).orElseThrow(
                        () -> new NotFoundException("Пользователя с id: " + id + " не нашлось"));
        return issueQrCode(user);
    }

    @Transactional
    public QRCodeResponseDTO getActiveQrCode(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("Пользователя с id: " + id + " не нашлось");
        }

        List<UserAccessKey> activeKeys = userAccessKeyRepository.getUserActiveKeys(id);

        if (activeKeys.isEmpty()) {
            throw new NotFoundException(
                    "Активного ключа у пользователя с id: " + id + " не нашлось");
        }

        UserAccessKey latestKey = activeKeys.get(0);

        return userAccessKeyMapper.toDto(latestKey);
    }

    @Transactional
    public CheckInResponseDTO checkIn(UUID uuid) {
        UserAccessKey targetKey =
                userAccessKeyRepository.findById(uuid).orElseThrow(
                        () -> new NotFoundException("Ключа с таким UUID: " + uuid + " не нашлось"));
        if (!targetKey.getIsActive()) {
            throw new UserAccessDeniedException("Доступ для QR кода: " + uuid + " запрещен");
        }
        User user = targetKey.getUser();
        QRCodeResponseDTO newCode = issueQrCode(user);
        return userAccessKeyMapper.toCheckInDto(user, newCode);
    }

    @Transactional
    public void deleteQrCode(UUID uuid) {
        if (!userAccessKeyRepository.existsById(uuid)) {
            throw new NotFoundException("Ключа с таким UUID: " + uuid + " не нашлось");
        }
        userAccessKeyRepository.deleteById(uuid);
    }
}
