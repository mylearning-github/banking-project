package com.banking.notification_service.service.impl;

import com.banking.notification_service.dto.NotificationRequestDto;
import com.banking.notification_service.dto.NotificationResponseDto;
import com.banking.notification_service.entity.Notification;
import com.banking.notification_service.enums.DeliveryStatus;
import com.banking.notification_service.exception.NotificationDeliveryException;
import com.banking.notification_service.exception.NotificationNotFoundException;
import com.banking.notification_service.exception.NotificationNotRetryableException;
import com.banking.notification_service.provider.NotificationProvider;
import com.banking.notification_service.repository.NotificationRepository;
import com.banking.notification_service.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;
    private final List<NotificationProvider> providers;
    private final int maxAttempts;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            List<NotificationProvider> providers,
            @Value("${notification.retry.max-attempts:3}") int maxAttempts
    ) {
        this.notificationRepository = notificationRepository;
        this.providers = providers;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public NotificationResponseDto create(NotificationRequestDto request) {
        Notification existing = notificationRepository
                .findByEventKeyAndChannel(request.eventKey(), request.channel())
                .orElse(null);
        if (existing != null) {
            return toResponse(existing);
        }

        Notification notification = new Notification();
        notification.setNotificationReference("NTF-" + UUID.randomUUID());
        notification.setEventKey(request.eventKey());
        notification.setCustomerId(request.customerId());
        notification.setReferenceId(request.referenceId());
        notification.setNotificationType(request.notificationType());
        notification.setChannel(request.channel());
        notification.setRecipient(request.recipient());
        notification.setSubject(request.subject());
        notification.setMessage(request.message());
        notification.setDeliveryStatus(DeliveryStatus.PENDING);
        notification.setRetryCount(0);

        try {
            notification = notificationRepository.saveAndFlush(notification);
        } catch (DataIntegrityViolationException exception) {
            Notification duplicate = notificationRepository
                    .findByEventKeyAndChannel(request.eventKey(), request.channel())
                    .orElse(null);
            if (duplicate != null) {
                return toResponse(duplicate);
            }
            throw exception;
        }

        return toResponse(deliver(notification));
    }

    @Override
    public NotificationResponseDto getByReference(String reference) {
        return notificationRepository.findByNotificationReference(reference)
                .map(NotificationServiceImpl::toResponse)
                .orElseThrow(() -> new NotificationNotFoundException(reference));
    }

    @Override
    public List<NotificationResponseDto> getByCustomerId(Long customerId) {
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Customer id must be a positive number.");
        }
        return notificationRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(NotificationServiceImpl::toResponse)
                .toList();
    }

    @Override
    public NotificationResponseDto retryByReference(String reference) {
        Notification notification = notificationRepository
                .findByNotificationReference(reference)
                .orElseThrow(() -> new NotificationNotFoundException(reference));

        if (notification.getDeliveryStatus() != DeliveryStatus.FAILED) {
            throw new NotificationNotRetryableException(
                    "Only failed notifications can be retried."
            );
        }
        if (notification.getRetryCount() >= maxAttempts) {
            throw new NotificationNotRetryableException(
                    "Notification has reached the maximum delivery attempts."
            );
        }
        return toResponse(deliver(notification));
    }

    @Override
    public void retry(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElse(null);
        if (notification == null
                || notification.getDeliveryStatus() != DeliveryStatus.FAILED
                || notification.getRetryCount() >= maxAttempts) {
            return;
        }

        deliver(notification);
    }

    private Notification deliver(Notification notification) {
        notification.setRetryCount(notification.getRetryCount() + 1);
        try {
            providerFor(notification).send(notification);
            notification.setDeliveryStatus(DeliveryStatus.SENT);
            notification.setFailureReason(null);
            notification.setSentAt(LocalDateTime.now());
        } catch (NotificationDeliveryException exception) {
            notification.setDeliveryStatus(DeliveryStatus.FAILED);
            notification.setFailureReason(limitFailureReason(exception.getMessage()));
            LOGGER.warn(
                    "Notification {} delivery attempt {} failed: {}",
                    notification.getNotificationReference(),
                    notification.getRetryCount(),
                    exception.getMessage()
            );
        }
        return notificationRepository.saveAndFlush(notification);
    }

    private NotificationProvider providerFor(Notification notification) {
        return providers.stream()
                .filter(provider -> provider.channel() == notification.getChannel())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No notification provider configured for " + notification.getChannel()
                ));
    }

    private static String limitFailureReason(String reason) {
        if (reason == null) {
            return "Notification delivery failed.";
        }
        return reason.length() <= 500 ? reason : reason.substring(0, 500);
    }

    private static NotificationResponseDto toResponse(Notification notification) {
        return new NotificationResponseDto(
                notification.getId(),
                notification.getNotificationReference(),
                notification.getEventKey(),
                notification.getCustomerId(),
                notification.getReferenceId(),
                notification.getNotificationType(),
                notification.getChannel(),
                notification.getRecipient(),
                notification.getSubject(),
                notification.getMessage(),
                notification.getDeliveryStatus(),
                notification.getRetryCount(),
                notification.getFailureReason(),
                notification.getCreatedAt(),
                notification.getSentAt(),
                notification.getUpdatedAt()
        );
    }
}
