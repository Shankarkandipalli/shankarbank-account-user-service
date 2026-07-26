package com.user_account_service.dtos;

import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserStatisticsDto {

    private Long totalUsers;
    private Long ActiveUsers;
    private Long inactiveUsers;
    private Long totalAccounts;
    private Long averageAccountPerUser;
    private Long customerAccounts;
    private Long adminsAccounts;
}
