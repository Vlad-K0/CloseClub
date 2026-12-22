package com.vladko.closeclub.controller;

import com.vladko.closeclub.dto.AllUsersResponseDTO;
import com.vladko.closeclub.dto.CreateUserDTO;
import com.vladko.closeclub.dto.UpdateUserDTO;
import com.vladko.closeclub.dto.UserResponseDTO;
import com.vladko.closeclub.service.UserService;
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

@RestController
@RequestMapping("api/v1/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<AllUsersResponseDTO> getAllUsers() {
        AllUsersResponseDTO body = service.getAllUsers();
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(
            @Valid @RequestBody CreateUserDTO createUserDTO) {
        UserResponseDTO body = service.saveUser(createUserDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @Valid @RequestBody UpdateUserDTO updateUserDTO, @PathVariable Integer id) {
        UserResponseDTO body = service.updateUser(updateUserDTO, id);
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findUser(@PathVariable Integer id) {
        UserResponseDTO body = service.findUser(id);
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }


}
