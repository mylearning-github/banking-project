package com.banking.notification_service.provider;

import com.banking.notification_service.entity.Notification;
import com.banking.notification_service.enums.NotificationChannel;
import com.banking.notification_service.exception.NotificationDeliveryException;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationProvider implements NotificationProvider {

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.SMS;
    }

    @Override
    public void send(Notification notification) {
        throw new NotificationDeliveryException("SMS delivery provider is not configured.");
    }
}
