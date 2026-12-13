package com.banking.notification_service.dto;

import com.banking.notification_service.enums.NotificationChannel;
import com.banking.notification_service.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NotificationRequestDto(
        @NotBlank
        @Size(max = 100)
        String eventKey,

        @NotNull
        @Positive
        Long customerId,

        @NotBlank
        @Size(max = 100)
        String referenceId,

        @NotNull
        NotificationType notificationType,

        @NotNull
        NotificationChannel channel,

        @NotBlank
        @Size(max = 255)
        String recipient,

        @NotBlank
        @Size(max = 255)
        String subject,

        @NotBlank
        String message
) {
}
