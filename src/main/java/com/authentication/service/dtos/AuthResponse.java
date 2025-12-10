package com.authentication.service.dtos;



import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
	
    private String token;
    private String message;
    private UUID userId;
    
}
