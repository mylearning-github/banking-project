package com.banking.notification_service.service;

import com.banking.notification_service.dto.NotificationRequestDto;
import com.banking.notification_service.dto.NotificationResponseDto;

import java.util.List;

public interface NotificationService {

    NotificationResponseDto create(NotificationRequestDto request);

    NotificationResponseDto getByReference(String reference);

    List<NotificationResponseDto> getByCustomerId(Long customerId);

    NotificationResponseDto retryByReference(String reference);

    void retry(Long notificationId);
}
