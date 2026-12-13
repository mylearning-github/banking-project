package com.banking.notification_service.repository;

import com.banking.notification_service.entity.Notification;
import com.banking.notification_service.enums.DeliveryStatus;
import com.banking.notification_service.enums.NotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByNotificationReference(String notificationReference);

    Optional<Notification> findByEventKeyAndChannel(
            String eventKey,
            NotificationChannel channel
    );

    List<Notification> findAllByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Notification> findAllByReferenceIdOrderByCreatedAtDesc(String referenceId);

    List<Notification> findAllByDeliveryStatusOrderByCreatedAtAsc(DeliveryStatus deliveryStatus);

    List<Notification> findByDeliveryStatusAndRetryCountLessThanOrderByCreatedAtAsc(
            DeliveryStatus deliveryStatus,
            Integer retryCount,
            Pageable pageable
    );
}
