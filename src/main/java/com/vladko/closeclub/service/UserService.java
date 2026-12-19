package com.vladko.closeclub.service;

import com.vladko.closeclub.dto.AllUsersResponseDTO;
import com.vladko.closeclub.dto.CreateUserDTO;
import com.vladko.closeclub.dto.QRCodeResponseDTO;
import com.vladko.closeclub.dto.UpdateUserDTO;
import com.vladko.closeclub.dto.UserResponseDTO;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.exception.NotFoundException;
import com.vladko.closeclub.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserAccessKeyService accessKeyService;

    public UserService(UserRepository repositoryUser, UserAccessKeyService accessKeyService) {
        this.userRepository = repositoryUser;
        this.accessKeyService = accessKeyService;
    }

    @Transactional(readOnly = true)
    public AllUsersResponseDTO getAllUsers() {
        List<User> allUsers = userRepository.getAllUsers();
        List<UserResponseDTO> response = new ArrayList<>();
        for (User user : allUsers) {
            response.add(userToUserResponseDTO(user));
        }
        return new AllUsersResponseDTO(response);
    }

    @Transactional
    public UserResponseDTO saveUser(CreateUserDTO createUserDTO) {
        User createUser = createUserDTOtoUser(createUserDTO);
        User responseUser = userRepository.save(createUser);
        accessKeyService.issueQrCode(responseUser);
        return userToUserResponseDTO(responseUser);
    }

    @Transactional
    public void deleteUser(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("Пользователя с id: " + id + " не нашлось");
        }
        userRepository.deleteById(id);
    }

    @Transactional
    public UserResponseDTO updateUser(UpdateUserDTO updateUserDTO, Integer id) {
        User responseUser =
                userRepository.findById(id).orElseThrow(
                        () -> new NotFoundException("Пользователя с id: " + id + " не нашлось"));
        responseUser.setName(updateUserDTO.name());
        return userToUserResponseDTO(responseUser);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findUser(Integer id) {
        User user =
                userRepository.findById(id).orElseThrow(
                        () -> new NotFoundException("Пользователя с id: " + id + " не нашлось"));
        return userToUserResponseDTO(user);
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
