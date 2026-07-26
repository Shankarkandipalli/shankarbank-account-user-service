package com.user_account_service.service;

import com.user_account_service.dtos.ApiResponse;
import com.user_account_service.dtos.AuthResponse;
import com.user_account_service.dtos.LoginRequest;
import com.user_account_service.dtos.RegistractionRequest;

public interface AuthService {

    ApiResponse<AuthResponse> register(RegistractionRequest registractionRequest);

    ApiResponse<AuthResponse> login(LoginRequest loginRequest);
}
