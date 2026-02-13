package com.mx.core.interfaces.rest.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

    @Email @NotBlank 
    String email,
    
    @NotBlank 
    String password,
    
    @Size(max = 255, message = "Device ID must not exceed 255 characters")
    String deviceId  // Optional: cliente puede enviar un identificador único del dispositivo
){}
