package com.ducbao.notificationservice.service;

import com.ducbao.notificationservice.entity.Notification;
import com.ducbao.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

    @Override
    public Notification getNotification(String id) {
        Notification notification = notificationRepository.findById(id).orElseThrow(() -> new RuntimeException("Get Notification failed"));
        log.info("Get notification successfully");
        return notification;
    }
}
