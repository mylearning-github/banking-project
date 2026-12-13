package com.banking.notification_service.provider;

import com.banking.notification_service.entity.Notification;
import com.banking.notification_service.enums.NotificationChannel;
import com.banking.notification_service.exception.NotificationDeliveryException;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationProvider implements NotificationProvider {

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(Notification notification) {
        throw new NotificationDeliveryException("Email delivery provider is not configured.");
    }
}
