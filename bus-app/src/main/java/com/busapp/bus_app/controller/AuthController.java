package com.busapp.bus_app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.busapp.bus_app.model.User;
import com.busapp.bus_app.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // Register endpoint
    @PostMapping("/register")
    public String register(@RequestBody User user) {
        return authService.registerUser(user.getUsername(), user.getPassword());
    }

    // Login endpoint
    @PostMapping("/login")
    public String login(@RequestBody User user) {
        return authService.loginUser(user.getUsername(), user.getPassword());
    }
}
