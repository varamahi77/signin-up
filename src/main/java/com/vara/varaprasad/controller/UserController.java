
package com.vara.varaprasad.controller;

import com.vara.varaprasad.dto.UserRequest;
import com.vara.varaprasad.dto.UserResponse;
import com.vara.varaprasad.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // SIGN UP
    @PostMapping("/signup")
    public ResponseEntity<UserResponse> signup(
            @Valid @RequestBody UserRequest request) {

        UserResponse response = userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // SIGN IN
    @PostMapping("/signin")
    public ResponseEntity<UserResponse> signin(
            @Valid @RequestBody UserRequest request) {

        UserResponse response = userService.loginUser(request);

        return ResponseEntity.ok(response);
    }
}
