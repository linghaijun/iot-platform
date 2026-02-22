package com.iot.alert.service;

public interface AlertNotificationService {
    
    void sendEmailNotification(String to, String subject, String content);
    
    void sendSmsNotification(String phone, String content);
    
    void sendWebhookNotification(String url, String payload);
}
