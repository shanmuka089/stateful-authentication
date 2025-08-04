package com.example.stateful_authentication.controller;


import com.example.stateful_authentication.entities.UserDto;
import com.example.stateful_authentication.entities.UserEntity;
import com.example.stateful_authentication.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApplicationController
{
    @Autowired
    private UserService userService;
    
    @GetMapping("/welcome")
    public String index()
    {
        return "Hello World!";
    }
    
    
    @PostMapping("/register")
    public ResponseEntity<UserEntity> registerUser(@RequestBody UserDto userDto) {
        UserEntity result = userService.saveUser(userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    @GetMapping("/error")
    public ResponseEntity<String> error() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Authentication failed. Please try again.");
    }
    
    @PostMapping("/user-login")
    public ResponseEntity<String> login(@RequestBody UserDto userDto, HttpServletRequest request, HttpServletResponse response) {
        userService.loginUser(userDto, request, response);
        return ResponseEntity.status(HttpStatus.OK).body("Login successful.");
    }
    
    @PostMapping("/user-logout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        userService.logoutUser(request, response);
        return ResponseEntity.status(HttpStatus.OK).body("Logout successful.");
    }
    
}
