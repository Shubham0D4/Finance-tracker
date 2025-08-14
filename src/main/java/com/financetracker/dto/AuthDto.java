package com.financetracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AuthDto {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JwtResponse {
        private String token;
        private String type = "Bearer";
        private UserDto.UserResponse user;
        
        public JwtResponse(String token, UserDto.UserResponse user) {
            this.token = token;
            this.user = user;
        }
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApiResponse {
        private Boolean success;
        private String message;
        private Object data;
        
        public ApiResponse(Boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}
