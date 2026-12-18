package com.vladko.closeclub.controller;

import com.vladko.closeclub.dto.*;
import com.vladko.closeclub.exception.NotFoundException;
import com.vladko.closeclub.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<AllUsersResponseDTO> getAllUsers(){
        AllUsersResponseDTO body = service.getAllUsers();
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @PostMapping
    public ResponseEntity<UserWithQRResponseDTO> createUser(@Valid @RequestBody CreateUserDTO createUserDTO) {
        UserWithQRResponseDTO body = service.saveUser(createUserDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Integer id) {
        service.deleteUser(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@Valid @RequestBody UpdateUserDTO updateUserDTO, @PathVariable Integer id){
        UserResponseDTO body = service.updateUser(updateUserDTO, id);
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findUser(@PathVariable Integer id){
        UserResponseDTO body = service.findUser(id);
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException ex){
        ErrorResponse body = new ErrorResponse(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        pd.setTitle("Invalid request");
        ex.getFieldErrors().forEach(fe ->
                pd.setProperty(fe.getField(), fe.getDefaultMessage()));
        return pd;
    }

}
