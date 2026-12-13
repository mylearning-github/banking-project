package com.banking.notification_service.dto;

import com.banking.notification_service.enums.DeliveryStatus;
import com.banking.notification_service.enums.NotificationChannel;
import com.banking.notification_service.enums.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponseDto(
        Long id,
        String notificationReference,
        String eventKey,
        Long customerId,
        String referenceId,
        NotificationType notificationType,
        NotificationChannel channel,
        String recipient,
        String subject,
        String message,
        DeliveryStatus deliveryStatus,
        Integer retryCount,
        String failureReason,
        LocalDateTime createdAt,
        LocalDateTime sentAt,
        LocalDateTime updatedAt
) {
}
