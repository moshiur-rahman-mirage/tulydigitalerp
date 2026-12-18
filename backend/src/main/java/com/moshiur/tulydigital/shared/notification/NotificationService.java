package com.moshiur.tulydigital.shared.notification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private NotificationController notificationController;

    public void notifyPreparer(String preparerId, String message) {
        notificationController.sendNotification(preparerId, message);
    }

    public void notifyApprover(String approverId, String message) {
        notificationController.sendNotification(approverId, message);
    }
}
