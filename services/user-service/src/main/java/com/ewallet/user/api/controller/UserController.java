package com.ewallet.user.api.controller;

import com.ewallet.user.api.dto.CreateUserRequest;
import com.ewallet.user.api.dto.UserResponse;
import com.ewallet.user.application.port.in.CreateUserUseCase;
import com.ewallet.user.application.port.in.GetUserUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;

    public UserController(CreateUserUseCase createUserUseCase, GetUserUseCase getUserUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.getUserUseCase = getUserUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        var user = createUserUseCase.createUser(request.fullName(), request.email(), request.phoneNumber(), request.username());
        return UserResponse.from(user);
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable UUID id) {
        return UserResponse.from(getUserUseCase.getById(id));
    }
}
