package com.vladko.closeclub.service;

import com.vladko.closeclub.dto.*;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.exception.NotFoundException;
import com.vladko.closeclub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository repositoryUser;
    private final UserAccessKeyService accessKeyService;

    public UserService(UserRepository repositoryUser, UserAccessKeyService accessKeyService) {
        this.repositoryUser = repositoryUser;
        this.accessKeyService = accessKeyService;

    }

    @Transactional(readOnly = true)
    public AllUsersResponseDTO getAllUsers() {
        List<User> allUsers = repositoryUser.findAll();
        List<UserResponseDTO> response = new ArrayList<>();
        for (User user : allUsers){
            response.add(userToUserResponseDTO(user));
        }
        return new AllUsersResponseDTO(response);
    }

    @Transactional
    public UserWithQRResponseDTO saveUser(CreateUserDTO createUserDTO) {
        User createUser = createUserDTOtoUser(createUserDTO);
        User responseUser = repositoryUser.save(createUser);
        QRCodeResponseDTO responseDTO = accessKeyService.createQrCode(responseUser);
        return new UserWithQRResponseDTO(responseUser.getId(), responseUser.getName(), responseDTO.qrcode());
    }

    @Transactional
    public void deleteUser(Integer id) {
        if (!repositoryUser.existsById(id)) {
            throw new NotFoundException("Пользователя с id: " + id + " не нашлось");
        }
        repositoryUser.deleteById(id);
    }

    @Transactional
    public UserResponseDTO updateUser(UpdateUserDTO updateUserDTO, Integer id) {
        Optional<User> user = repositoryUser.findById(id);
        if (user.isEmpty()) {
            throw new NotFoundException("Пользователя с id: " + id + " не нашлось");
        }
        User responseUser = user.get();
        responseUser.setName(updateUserDTO.name());
        return userToUserResponseDTO(responseUser);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findUser(Integer id) {
        Optional<User> user = repositoryUser.findById(id);
        if (user.isEmpty()) {
            throw new NotFoundException("Пользователя с id: " + id + " не нашлось");
        }
        User responseUser = user.get();
        return userToUserResponseDTO(responseUser);
    }

    private User createUserDTOtoUser(CreateUserDTO createUserDTO) {
        return User.builder().name(createUserDTO.name()).build();
    }

    private UserResponseDTO userToUserResponseDTO(User user) {
        List<QRCodeResponseDTO> keys = user.getKeys().stream()
                .map(UserAccessKeyService::keyToResponseDTO)
                .toList();
        return new UserResponseDTO(user.getId(), user.getName(), keys);
    }
}
