package com.banking.notification_service.controller;

import com.banking.notification_service.dto.NotificationRequestDto;
import com.banking.notification_service.dto.NotificationResponseDto;
import com.banking.notification_service.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    public ResponseEntity<NotificationResponseDto> create(
            @Valid @RequestBody NotificationRequestDto request
    ) {
        return ResponseEntity.accepted().body(notificationService.create(request));
    }

    @GetMapping("/{reference}")
    public ResponseEntity<NotificationResponseDto> getByReference(
            @PathVariable String reference
    ) {
        return ResponseEntity.ok(notificationService.getByReference(reference));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<NotificationResponseDto>> getByCustomerId(
            @PathVariable Long customerId
    ) {
        return ResponseEntity.ok(notificationService.getByCustomerId(customerId));
    }

    @PostMapping("/{reference}/retry")
    public ResponseEntity<NotificationResponseDto> retry(@PathVariable String reference) {
        return ResponseEntity.ok(notificationService.retryByReference(reference));
    }
}
