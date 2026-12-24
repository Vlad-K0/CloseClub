package com.vladko.closeclub.service;

import com.vladko.closeclub.dto.AllUsersResponseDTO;
import com.vladko.closeclub.dto.CreateUserDTO;
import com.vladko.closeclub.dto.UpdateUserDTO;
import com.vladko.closeclub.dto.UserResponseDTO;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.exception.NotFoundException;
import com.vladko.closeclub.mapper.UserAccessKeyMapper;
import com.vladko.closeclub.mapper.UserAccessKeyMapperImpl;
import com.vladko.closeclub.mapper.UserMapper;
import com.vladko.closeclub.mapper.UserMapperImpl;
import com.vladko.closeclub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {
    @Mock
    UserAccessKeyService accessKeyService;

    @Mock
    UserRepository repository;

    UserService service;

    private final UserAccessKeyMapper userAccessKeyMapper = new UserAccessKeyMapperImpl();
    private final UserMapper userMapper = new UserMapperImpl(userAccessKeyMapper);

    private User user(int id, String name) {
        return User.builder()
                .id(id)
                .name(name)
                .build();
    }

    User ivan   = user(1, "Иван");
    User galina = user(2, "Галина");

    @BeforeEach
    void initService(){
        service = new UserService(repository, accessKeyService, userMapper);
    }

    @Test
    void getAllUsersTest(){
        when(repository.getAllUsers()).thenReturn(List.of(ivan, galina));
        AllUsersResponseDTO result = service.getAllUsers();

        assertThat(result.users()).containsExactly(
                new UserResponseDTO(1, "Иван", List.of()),
                new UserResponseDTO(2, "Галина", List.of()));

        verify(repository).getAllUsers();

    }

    @Test
    void getAllUsersEmptyTest() {
        when(repository.getAllUsers()).thenReturn(List.of());

        AllUsersResponseDTO result = service.getAllUsers();

        assertThat(result.users()).isEmpty();
        verify(repository).getAllUsers();
    }

    @Test
    void saveUserTest(){
        CreateUserDTO createUserDTO = new CreateUserDTO(ivan.getName());
        when(repository.save(any(User.class))).thenReturn(ivan);

        UserResponseDTO result = service.saveUser(createUserDTO);

        assertThat(result).isEqualTo(new UserResponseDTO(ivan.getId(), "Иван", List.of()));
        verify(accessKeyService).issueQrCode(ivan);
    }

    @Test
    void deleteUserTest() {
        when(repository.existsById(ivan.getId())).thenReturn(true);

        service.deleteUser(ivan.getId());

        verify(repository).deleteById(ivan.getId());
    }

    @Test
    void deleteUserNotFoundTest() {
        when(repository.existsById(ivan.getId())).thenReturn(false);

        assertThatThrownBy(() -> service.deleteUser(ivan.getId()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Пользователя с id: " + ivan.getId() + " не нашлось");

        verify(repository, never()).deleteById(any());
    }

    @Test
    void updateUserTest() {
        when(repository.findById(ivan.getId())).thenReturn(Optional.of(ivan));
        UpdateUserDTO updateUserDTO = new UpdateUserDTO("Стас");

        UserResponseDTO result = service.updateUser(updateUserDTO, ivan.getId());

        assertThat(ivan.getName()).isEqualTo("Стас");
        assertThat(result).isEqualTo(new UserResponseDTO(ivan.getId(), "Стас", List.of()));
    }

    @Test
    void updateUserNotFoundTest() {
        when(repository.findById(ivan.getId())).thenReturn(Optional.empty());
        UpdateUserDTO updateUserDTO = new UpdateUserDTO("Иван Новиков");

        assertThatThrownBy(() -> service.updateUser(updateUserDTO, ivan.getId()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Пользователя с id: " + ivan.getId() + " не нашлось");
    }

    @Test
    void findUserTest() {
        when(repository.findById(galina.getId())).thenReturn(Optional.of(galina));

        UserResponseDTO result = service.findUser(galina.getId());

        assertThat(result).isEqualTo(new UserResponseDTO(galina.getId(), "Галина", List.of()));
        verify(repository).findById(galina.getId());
    }

    @Test
    void findUserNotFoundTest() {
        when(repository.findById(ivan.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findUser(ivan.getId()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Пользователя с id: " + ivan.getId() + " не нашлось");
    }

}
