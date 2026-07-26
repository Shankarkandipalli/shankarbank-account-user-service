package com.user_account_service.service.Impl;

import com.user_account_service.dtos.*;
import com.user_account_service.entity.Account;
import com.user_account_service.entity.Role;
import com.user_account_service.entity.User;
import com.user_account_service.enums.AccountStatus;
import com.user_account_service.enums.AccountType;
import com.user_account_service.enums.Currency;
import com.user_account_service.exception.BadRequestException;
import com.user_account_service.exception.NotFoundException;
import com.user_account_service.kafka.dto.UserRegistractionEvent;
import com.user_account_service.kafka.service.AccountEventPublisher;
import com.user_account_service.repository.AccountRepository;
import com.user_account_service.repository.RoleRepository;
import com.user_account_service.repository.UserRepository;
import com.user_account_service.security.JwtService;
import com.user_account_service.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@RequiredArgsConstructor
@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ModelMapper modelMapper;
    private final AccountEventPublisher accountEventPublisher;

    @Override
    public ApiResponse<AuthResponse> register(RegistractionRequest registrationRequest) {

        log.info("Registration request received for email: {}", registrationRequest.getEmail());

        if (userRepository.existsByEmail(registrationRequest.getEmail())) {
            log.warn("Registration failed - Email already exists: {}", registrationRequest.getEmail());

            throw new BadRequestException(
                    "Account already exists for email: " + registrationRequest.getEmail());
        }

        Set<Role> roles = new HashSet<>();

        String roleName = (registrationRequest.getRole() != null
                && !registrationRequest.getRole().isBlank())
                ? registrationRequest.getRole().toUpperCase()
                : "CUSTOMER";

        Role databaseRole = roleRepository.findByName(roleName)
                .orElseThrow(() -> {
                    log.error("Role not found: {}", roleName);
                    return new NotFoundException("Role with name '" + roleName + "' not found");
                });

        roles.add(databaseRole);

        User user = User.builder()
                .firstName(registrationRequest.getFirstName())
                .lastName(registrationRequest.getLastName())
                .phoneNumber(registrationRequest.getPhoneNumber())
                .email(registrationRequest.getEmail())
                .password(passwordEncoder.encode(registrationRequest.getPassword()))
                .enabled(true)
                .roles(roles)
                .build();

        User savedUser = userRepository.save(user);

        String accountNumbers = generateUniqueAccountNumber();
        Account accountToSaveDb = Account.builder()
                .accountNumber(accountNumbers)
                .balance(BigDecimal.ZERO)
                .currency(Currency.USD)
                .accountType(AccountType.SAVING)
                .accountStatus(AccountStatus.ACTIVE)
                .user(savedUser)
                .build();

        accountRepository.save(accountToSaveDb);

        UserRegistractionEvent userRegistractionEvent = UserRegistractionEvent.builder()
                .email(savedUser.getEmail()).email(savedUser.getEmail())
                .lastName(savedUser.getLastName()).phoneNumber(savedUser.getPhoneNumber())
                .accountNumber(accountNumbers).bankName("Shankar Bank").build();
        accountEventPublisher.publishUserRegisteredEvent(userRegistractionEvent);

        log.info("User registered successfully | User ID: {} | Email: {}",
                savedUser.getId(), savedUser.getEmail());

        String token = jwtService.generateToken(savedUser.getEmail());

        log.info("JWT token generated successfully for user: {}", savedUser.getEmail());

        UserDTO userDTO = modelMapper.map(savedUser, UserDTO.class);

        AuthResponse authResponse = AuthResponse.builder()
                .token(token)
                .user(userDTO)
                .build();

        return new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "User registered successfully",
                authResponse
        );
    }

    @Override
    public ApiResponse<AuthResponse> login(LoginRequest loginRequest) {

        log.info("Login request received for email: {}", loginRequest.getEmail());

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed - User not found | Email: {}", loginRequest.getEmail());
                    return new NotFoundException("User not found");
                });

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            log.warn("Login failed - Invalid password | Email: {}", loginRequest.getEmail());
            throw new BadRequestException("Invalid email or password" + loginRequest.getEmail());
        }

        if (!user.isEnabled()) {
            log.warn("Login failed - User account is disabled | Email: {}", loginRequest.getEmail());
            throw new BadRequestException("User account is disabled");
        }

        String token = jwtService.generateToken(user.getEmail());

        log.info("JWT token generated successfully for user: {}", user.getEmail());

        UserDTO userDTO = modelMapper.map(user, UserDTO.class);

        AuthResponse authResponse = AuthResponse.builder()
                .token(token)
                .user(userDTO)
                .build();

        log.info("User logged in successfully | User ID: {} | Email: {}",
                user.getId(), user.getEmail());

        return new ApiResponse<>(
                HttpStatus.OK.value(),
                "User logged in successfully",
                authResponse
        );
    }

    private String generateUniqueAccountNumber() {
        String uniqueAccountNumber = UUID.randomUUID().toString();

        ThreadLocalRandom random = ThreadLocalRandom.current();
        do {
            int randomInt = random.nextInt(100_000_000);
            uniqueAccountNumber = String.format("00%08d", randomInt);
        } while (accountRepository.existsByAccountNumber(uniqueAccountNumber));
        return uniqueAccountNumber;
    }

}