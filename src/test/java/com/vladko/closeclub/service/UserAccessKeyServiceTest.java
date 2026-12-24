package com.vladko.closeclub.service;

import com.vladko.closeclub.dto.CheckInResponseDTO;
import com.vladko.closeclub.dto.QRCodeResponseDTO;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.entity.UserAccessKey;
import com.vladko.closeclub.exception.NotFoundException;
import com.vladko.closeclub.exception.UserAccessDeniedException;
import com.vladko.closeclub.mapper.UserAccessKeyMapper;
import com.vladko.closeclub.mapper.UserAccessKeyMapperImpl;
import com.vladko.closeclub.repository.UserAccessKeyRepository;
import com.vladko.closeclub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserAccessKeyServiceTest {

    @Mock
    UserAccessKeyRepository accessKeyRepository;

    @Mock
    UserRepository userRepository;

    private final UserAccessKeyMapper userAccessKeyMapper = new UserAccessKeyMapperImpl();

    UserAccessKeyService service;

    private UserAccessKey key(UUID uuid, User owner, boolean active) {
        return UserAccessKey.builder()
                .id(uuid)
                .user(owner)
                .isActive(active)
                .createdAt(OffsetDateTime.now().minusHours(1))
                .build();
    }

    User ivan = new User(1, "Иван", List.of());

    private static final UUID IVAN_KEY_ACTIVE  = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID IVAN_KEY_ACTIVE_NEW  = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID IVAN_KEY_OLD     = UUID.fromString("33333333-3333-3333-3333-333333333333");

    UserAccessKey ivanActiveKey = key(IVAN_KEY_ACTIVE, ivan, true);
    UserAccessKey ivanNewActiveKey = key(IVAN_KEY_ACTIVE_NEW, ivan, true);
    UserAccessKey ivanOldKey    = key(IVAN_KEY_OLD, ivan, false);


    @BeforeEach
    void initService() {
        service = new UserAccessKeyService(accessKeyRepository, userRepository, userAccessKeyMapper);
    }

    @Test
    void issueQrCodeTest() {
        when(accessKeyRepository.getUserActiveKeys(any(Integer.class))).thenReturn(List.of(ivanActiveKey));
        when(accessKeyRepository.save(any(UserAccessKey.class))).thenReturn(ivanNewActiveKey);

        QRCodeResponseDTO result = service.issueQrCode(ivan);

        assertEquals(IVAN_KEY_ACTIVE_NEW, result.qrcode());
        assertTrue(result.active());
        assertFalse(ivanActiveKey.getIsActive());

        verify(accessKeyRepository).getUserActiveKeys(ivan.getId());

        ArgumentCaptor<UserAccessKey> captor = ArgumentCaptor.forClass(UserAccessKey.class);
        verify(accessKeyRepository).save(captor.capture());
        assertEquals(ivan, captor.getValue().getUser());
        assertTrue(captor.getValue().getIsActive());
    }

    @Test
    void issueQrCodeEmptyActiveKeysTest() {
        when(accessKeyRepository.getUserActiveKeys(any(Integer.class))).thenReturn(List.of());
        when(accessKeyRepository.save(any(UserAccessKey.class))).thenReturn(ivanNewActiveKey);

        QRCodeResponseDTO result = service.issueQrCode(ivan);

        assertThat(result.qrcode()).isEqualTo(IVAN_KEY_ACTIVE_NEW);
        assertThat(result.active()).isTrue();
        assertThat(result.createdAt()).isEqualTo(ivanNewActiveKey.getCreatedAt());

        verify(accessKeyRepository).getUserActiveKeys(ivan.getId());
        ArgumentCaptor<UserAccessKey> captor = ArgumentCaptor.forClass(UserAccessKey.class);
        verify(accessKeyRepository).save(captor.capture());
        assertEquals(ivan, captor.getValue().getUser());
        assertTrue(captor.getValue().getIsActive());
    }

    @Test
    void createNewCodeUserNotFoundTest() {
        int unknownId = 99;
        when(userRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createNewCode(unknownId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Пользователя с id: " + unknownId + " не нашлось");

        verify(accessKeyRepository, never()).save(any(UserAccessKey.class));
    }

    @Test
    void createNewCodeQrCodeTest() {
        when(userRepository.findById(ivan.getId())).thenReturn(Optional.of(ivan));
        when(accessKeyRepository.getUserActiveKeys(ivan.getId())).thenReturn(List.of(ivanActiveKey));
        when(accessKeyRepository.save(any(UserAccessKey.class))).thenReturn(ivanNewActiveKey);

        QRCodeResponseDTO result = service.createNewCode(ivan.getId());

        assertThat(result.qrcode()).isEqualTo(IVAN_KEY_ACTIVE_NEW);
        assertThat(result.active()).isTrue();
        assertThat(ivanActiveKey.getIsActive()).isFalse();

        ArgumentCaptor<UserAccessKey> captor = ArgumentCaptor.forClass(UserAccessKey.class);
        verify(accessKeyRepository).save(captor.capture());
        assertThat(captor.getValue().getUser()).isEqualTo(ivan);
        assertThat(captor.getValue().getIsActive()).isTrue();
    }

    @Test
    void getActiveQrCodeUserNotFoundTest() {
        int unknownId = 99;
        when(userRepository.existsById(unknownId)).thenReturn(false);

        assertThatThrownBy(() -> service.getActiveQrCode(unknownId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Пользователя с id: " + unknownId + " не нашлось");

        verifyNoInteractions(accessKeyRepository);
    }

    @Test
    void getActiveQrCodeNoActiveKeysTest() {
        when(userRepository.existsById(ivan.getId())).thenReturn(true);
        when(accessKeyRepository.getUserActiveKeys(ivan.getId())).thenReturn(List.of());

        assertThatThrownBy(() -> service.getActiveQrCode(ivan.getId()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Активного ключа у пользователя с id: " + ivan.getId() + " не нашлось");
    }

    @Test
    void getActiveQrCodeTakesFirstKeyTest() {
        when(userRepository.existsById(ivan.getId())).thenReturn(true);
        when(accessKeyRepository.getUserActiveKeys(ivan.getId()))
                .thenReturn(List.of(ivanActiveKey, ivanNewActiveKey));

        QRCodeResponseDTO result = service.getActiveQrCode(ivan.getId());

        assertThat(result.qrcode()).isEqualTo(IVAN_KEY_ACTIVE);
        assertThat(result.active()).isTrue();
        assertThat(result.createdAt()).isEqualTo(ivanActiveKey.getCreatedAt());
    }

    @Test
    void checkInKeyNotFoundTest() {
        UUID unknownUuid = UUID.fromString("99999999-9999-9999-9999-999999999999");
        when(accessKeyRepository.findById(unknownUuid)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.checkIn(unknownUuid))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Ключа с таким UUID: " + unknownUuid + " не нашлось");

        verify(accessKeyRepository, never()).save(any(UserAccessKey.class));
    }

    @Test
    void checkInInactiveKeyDeniedTest() {
        when(accessKeyRepository.findById(IVAN_KEY_OLD)).thenReturn(Optional.of(ivanOldKey));

        assertThatThrownBy(() -> service.checkIn(IVAN_KEY_OLD))
                .isInstanceOf(UserAccessDeniedException.class)
                .hasMessage("Доступ для QR кода: " + IVAN_KEY_OLD + " запрещен");

        verify(accessKeyRepository, never()).save(any(UserAccessKey.class));
    }

    @Test
    void checkInHappyPathTest() {
        when(accessKeyRepository.findById(IVAN_KEY_ACTIVE)).thenReturn(Optional.of(ivanActiveKey));
        when(accessKeyRepository.getUserActiveKeys(ivan.getId())).thenReturn(List.of(ivanActiveKey));
        when(accessKeyRepository.save(any(UserAccessKey.class))).thenReturn(ivanNewActiveKey);

        CheckInResponseDTO result = service.checkIn(IVAN_KEY_ACTIVE);


        assertThat(result.userName()).isEqualTo(ivan.getName());
        assertThat(result.newQrUuid()).isEqualTo(IVAN_KEY_ACTIVE_NEW);

        assertThat(ivanActiveKey.getIsActive()).isFalse();

        ArgumentCaptor<UserAccessKey> captor = ArgumentCaptor.forClass(UserAccessKey.class);
        verify(accessKeyRepository).save(captor.capture());
        assertThat(captor.getValue().getUser()).isEqualTo(ivan);
        assertThat(captor.getValue().getIsActive()).isTrue();
    }

    @Test
    void deleteQrCodeNotFoundTest() {
        when(accessKeyRepository.existsById(IVAN_KEY_OLD)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteQrCode(IVAN_KEY_OLD))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Ключа с таким UUID: " + IVAN_KEY_OLD + " не нашлось");

        verify(accessKeyRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    void deleteQrCodeHappyPathTest() {
        when(accessKeyRepository.existsById(IVAN_KEY_OLD)).thenReturn(true);

        service.deleteQrCode(IVAN_KEY_OLD);

        verify(accessKeyRepository).deleteById(IVAN_KEY_OLD);
    }

}
