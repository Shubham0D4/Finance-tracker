package com.financetracker.controller;

import com.financetracker.dto.AuthDto;
import com.financetracker.dto.UserDto;
import com.financetracker.security.JwtUtils;
import com.financetracker.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authentication management APIs")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<AuthDto.ApiResponse> registerUser(@Valid @RequestBody UserDto.RegisterRequest registerRequest) {
        UserDto.UserResponse userResponse = userService.createUser(registerRequest);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "User registered successfully!", userResponse);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/login")
    @Operation(summary = "Login user and get JWT token")
    public ResponseEntity<AuthDto.ApiResponse> loginUser(@Valid @RequestBody UserDto.LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsernameOrEmail(),
                        loginRequest.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        String jwt = jwtUtils.generateJwtToken(authentication);
        UserDto.UserResponse userResponse = userService.getUserByUsername(authentication.getName());
        
        AuthDto.JwtResponse jwtResponse = new AuthDto.JwtResponse(jwt, userResponse);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Login successful!", jwtResponse);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/logout")
    @Operation(summary = "Logout user (client-side token removal)")
    public ResponseEntity<AuthDto.ApiResponse> logoutUser() {
        // JWT is stateless, so logout is handled on client-side by removing the token
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Logout successful!");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/check-username")
    @Operation(summary = "Check if username is available")
    public ResponseEntity<AuthDto.ApiResponse> checkUsernameAvailability(@RequestParam String username) {
        Boolean isAvailable = !userService.existsByUsername(username);
        String message = isAvailable ? "Username is available" : "Username is already taken";
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, message, isAvailable);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/check-email")
    @Operation(summary = "Check if email is available")
    public ResponseEntity<AuthDto.ApiResponse> checkEmailAvailability(@RequestParam String email) {
        Boolean isAvailable = !userService.existsByEmail(email);
        String message = isAvailable ? "Email is available" : "Email is already in use";
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, message, isAvailable);
        return ResponseEntity.ok(response);
    }
}
