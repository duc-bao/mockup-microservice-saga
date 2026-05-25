package com.ducbao.notificationservice.controller;


import com.ducbao.common.api.ApiResponses;
import com.ducbao.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notification")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getNotification(@PathVariable("id") String id) {
        return ResponseEntity.ok(ApiResponses.ok(
                "200", "Get notification sucessfully", String.valueOf(HttpStatus.OK.value()), notificationService.getNotification(id)
        ));
    }
}
