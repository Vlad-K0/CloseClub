package com.vladko.closeclub.service;

import com.vladko.closeclub.dto.AllUsersResponseDTO;
import com.vladko.closeclub.dto.CreateUserDTO;
import com.vladko.closeclub.dto.UpdateUserDTO;
import com.vladko.closeclub.dto.UserResponseDTO;
import com.vladko.closeclub.entity.User;
import com.vladko.closeclub.exception.NotFoundException;
import com.vladko.closeclub.mapper.UserMapper;
import com.vladko.closeclub.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserAccessKeyService accessKeyService;
    private final UserMapper userMapper;

    public UserService(UserRepository repositoryUser, UserAccessKeyService accessKeyService, UserMapper userMapper) {
        this.userRepository = repositoryUser;
        this.accessKeyService = accessKeyService;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public AllUsersResponseDTO getAllUsers() {
        List<User> allUsers = userRepository.getAllUsers();
        return new AllUsersResponseDTO(userMapper.toDtoList(allUsers));
    }

    @Transactional
    public UserResponseDTO saveUser(CreateUserDTO createUserDTO) {
        User createUser = userMapper.toEntity(createUserDTO);
        User responseUser = userRepository.save(createUser);
        accessKeyService.issueQrCode(responseUser);
        return userMapper.toDto(responseUser);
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
        userMapper.update(responseUser, updateUserDTO);
        return userMapper.toDto(responseUser);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findUser(Integer id) {
        User user =
                userRepository.findById(id).orElseThrow(
                        () -> new NotFoundException("Пользователя с id: " + id + " не нашлось"));
        return userMapper.toDto(user);
    }

}
