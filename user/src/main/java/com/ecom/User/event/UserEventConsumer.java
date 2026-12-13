package com.ecom.User.event;

import com.ecom.User.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventConsumer {

    private final UserService userService;

    @KafkaListener(
            topics = "user-created",
            groupId = "user-service"
    )
    public void consumeUserCreatedEvent(
            UserCreatedEvent event) {

        log.info(
                "========== USER CREATED EVENT RECEIVED =========="
        );

        log.info(
                "Auth User ID: {}",
                event.getAuthUserId()
        );

        log.info(
                "Name: {}",
                event.getName()
        );

        log.info(
                "Contact Number: {}",
                event.getContactNumber()
        );

        userService.createUserFromEvent(event);

        log.info(
                "========== USER CREATED EVENT PROCESSED =========="
        );
    }
}