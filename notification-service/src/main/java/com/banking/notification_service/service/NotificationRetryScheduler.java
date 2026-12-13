package com.banking.notification_service.service;

import com.banking.notification_service.entity.Notification;
import com.banking.notification_service.enums.DeliveryStatus;
import com.banking.notification_service.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationRetryScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationRetryScheduler.class);

    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final int maxAttempts;
    private final int batchSize;

    public NotificationRetryScheduler(
            NotificationRepository notificationRepository,
            NotificationService notificationService,
            @Value("${notification.retry.max-attempts:3}") int maxAttempts,
            @Value("${notification.retry.batch-size:100}") int batchSize
    ) {
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
        this.maxAttempts = maxAttempts;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${notification.retry.fixed-delay:60000}")
    public void retryFailedNotifications() {
        for (Notification notification : notificationRepository
                .findByDeliveryStatusAndRetryCountLessThanOrderByCreatedAtAsc(
                        DeliveryStatus.FAILED,
                        maxAttempts,
                        PageRequest.of(0, batchSize)
                )) {
            try {
                notificationService.retry(notification.getId());
            } catch (RuntimeException exception) {
                LOGGER.error(
                        "Could not retry notification {}",
                        notification.getNotificationReference(),
                        exception
                );
            }
        }
    }
}
