package com.user_account_service.kafka.dto;

import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRegistractionEvent {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phoneNumber;
    private String accountNumber;
    private String bankName = "Shankar Bank";
}
