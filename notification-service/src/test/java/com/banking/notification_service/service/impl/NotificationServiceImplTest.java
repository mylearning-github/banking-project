package com.banking.notification_service.service.impl;

import com.banking.notification_service.dto.NotificationRequestDto;
import com.banking.notification_service.entity.Notification;
import com.banking.notification_service.enums.DeliveryStatus;
import com.banking.notification_service.enums.NotificationChannel;
import com.banking.notification_service.enums.NotificationType;
import com.banking.notification_service.exception.NotificationDeliveryException;
import com.banking.notification_service.provider.NotificationProvider;
import com.banking.notification_service.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationProvider provider;

    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(
                notificationRepository,
                List.of(provider),
                3
        );
    }

    @Test
    void returnsExistingNotificationForDuplicateEventAndChannel() {
        Notification existing = notification();
        existing.setDeliveryStatus(DeliveryStatus.SENT);
        existing.setRetryCount(1);
        when(notificationRepository.findByEventKeyAndChannel("payment-1", NotificationChannel.EMAIL))
                .thenReturn(Optional.of(existing));

        var result = notificationService.create(request());

        assertEquals(DeliveryStatus.SENT, result.deliveryStatus());
        verify(provider, never()).send(any());
        verify(notificationRepository, never()).saveAndFlush(any());
    }

    @Test
    void persistsFailedStatusAndReasonWhenProviderFails() {
        when(provider.channel()).thenReturn(NotificationChannel.EMAIL);
        when(notificationRepository.findByEventKeyAndChannel("payment-1", NotificationChannel.EMAIL))
                .thenReturn(Optional.empty());
        when(notificationRepository.saveAndFlush(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        org.mockito.Mockito.doThrow(new NotificationDeliveryException("Email unavailable"))
                .when(provider).send(any());

        var result = notificationService.create(request());

        assertEquals(DeliveryStatus.FAILED, result.deliveryStatus());
        assertEquals(1, result.retryCount());
        assertEquals("Email unavailable", result.failureReason());
        verify(notificationRepository, org.mockito.Mockito.times(2)).saveAndFlush(any());
    }

    @Test
    void retrySendsFailedNotificationAndMarksItSent() {
        when(provider.channel()).thenReturn(NotificationChannel.EMAIL);
        Notification existing = notification();
        existing.setId(3L);
        existing.setDeliveryStatus(DeliveryStatus.FAILED);
        existing.setRetryCount(1);
        when(notificationRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(notificationRepository.saveAndFlush(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        notificationService.retry(3L);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).saveAndFlush(captor.capture());
        assertEquals(DeliveryStatus.SENT, captor.getValue().getDeliveryStatus());
        assertEquals(2, captor.getValue().getRetryCount());
    }

    private static NotificationRequestDto request() {
        return new NotificationRequestDto(
                "payment-1",
                10L,
                "PAY-123",
                NotificationType.PAYMENT_SUCCESS,
                NotificationChannel.EMAIL,
                "customer@example.com",
                "Payment successful",
                "Your payment was completed."
        );
    }

    private static Notification notification() {
        Notification notification = new Notification();
        notification.setNotificationReference("NTF-test");
        notification.setEventKey("payment-1");
        notification.setCustomerId(10L);
        notification.setReferenceId("PAY-123");
        notification.setNotificationType(NotificationType.PAYMENT_SUCCESS);
        notification.setChannel(NotificationChannel.EMAIL);
        notification.setRecipient("customer@example.com");
        notification.setSubject("Payment successful");
        notification.setMessage("Your payment was completed.");
        notification.setDeliveryStatus(DeliveryStatus.PENDING);
        notification.setRetryCount(0);
        return notification;
    }
}
