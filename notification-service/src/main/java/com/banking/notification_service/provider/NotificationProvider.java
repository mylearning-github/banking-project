package com.banking.notification_service.provider;

import com.banking.notification_service.entity.Notification;
import com.banking.notification_service.enums.NotificationChannel;

public interface NotificationProvider {

    NotificationChannel channel();

    void send(Notification notification);
}
