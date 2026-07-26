package com.user_account_service.kafka.service;

import com.user_account_service.kafka.dto.UserRegistractionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Topic
    private static final String USER_TOPIC = "user_registered_event";

    public void publishUserRegisteredEvent(UserRegistractionEvent event) {

        log.info("Publishing User Registration Event for user with email: {} to topic: {}",
                event.getEmail(), USER_TOPIC);

        try {
            kafkaTemplate.send(USER_TOPIC, event.getEmail(), event);

            log.info("User Registration Event sent successfully for email: {}",
                    event.getEmail());

        } catch (Exception ex) {
            log.error(
                    "Error while sending User Registration Event for email: {}. Error: {}",
                    event.getEmail(),
                    ex.getMessage(),
                    ex
            );
        }
    }
}