package com.financetracker.controller;

import com.financetracker.dto.AuthDto;
import com.financetracker.dto.UserDto;
import com.financetracker.security.UserPrincipal;
import com.financetracker.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "User profile management APIs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<AuthDto.ApiResponse> getCurrentUser(@AuthenticationPrincipal UserPrincipal currentUser) {
        UserDto.UserResponse userResponse = userService.getUserById(currentUser.getId());
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "User profile retrieved successfully!", userResponse);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<AuthDto.ApiResponse> updateCurrentUser(@AuthenticationPrincipal UserPrincipal currentUser,
                                                                @Valid @RequestBody UserDto.UpdateUserRequest updateRequest) {
        UserDto.UserResponse userResponse = userService.updateUser(currentUser.getId(), updateRequest);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "User profile updated successfully!", userResponse);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/change-password")
    @Operation(summary = "Change user password")
    public ResponseEntity<AuthDto.ApiResponse> changePassword(@AuthenticationPrincipal UserPrincipal currentUser,
                                                             @Valid @RequestBody UserDto.ChangePasswordRequest changePasswordRequest) {
        userService.changePassword(currentUser.getId(), changePasswordRequest);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Password changed successfully!");
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/me")
    @Operation(summary = "Delete current user account")
    public ResponseEntity<AuthDto.ApiResponse> deleteCurrentUser(@AuthenticationPrincipal UserPrincipal currentUser) {
        userService.deleteUser(currentUser.getId());
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "User account deleted successfully!");
        return ResponseEntity.ok(response);
    }
}
