package com.academic.zkp.repository;

import com.academic.zkp.entity.Notification;
import com.academic.zkp.entity.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByStudent_StudentId(Long studentId);
    List<Notification> findByApplication_ApplicationId(Long applicationId);
    List<Notification> findByNotificationStatus(NotificationStatus notificationStatus);
}
