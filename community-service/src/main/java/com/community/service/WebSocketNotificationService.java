package com.community.service;

import com.community.common.dto.WebSocketMessage;
import com.community.common.enums.NotificationType;
import com.community.common.util.CommonUtils;
import com.community.entity.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;

    public void notifyBookingCreated(VenueBooking booking) {
        Map<String, Object> data = new HashMap<>();
        data.put("bookingId", booking.getId());
        data.put("venueId", booking.getVenueId());
        data.put("startTime", booking.getStartTime());
        data.put("endTime", booking.getEndTime());
        data.put("status", booking.getStatusCode());

        WebSocketMessage<Map<String, Object>> message = WebSocketMessage.of(
                NotificationType.BOOKING_CONFIRMED,
                data
        );

        sendToUser(booking.getBookerId(), message);
        log.info("发送预约创建通知: userId={}, bookingId={}", booking.getBookerId(), booking.getId());
    }

    public void notifyBookingConfirmed(VenueBooking booking) {
        Map<String, Object> data = new HashMap<>();
        data.put("bookingId", booking.getId());
        data.put("venueId", booking.getVenueId());
        data.put("status", booking.getStatusCode());

        WebSocketMessage<Map<String, Object>> message = WebSocketMessage.of(
                NotificationType.BOOKING_CONFIRMED,
                data
        );

        sendToUser(booking.getBookerId(), message);
        log.info("发送预约确认通知: userId={}, bookingId={}", booking.getBookerId(), booking.getId());
    }

    public void notifyBookingCancelled(VenueBooking booking) {
        Map<String, Object> data = new HashMap<>();
        data.put("bookingId", booking.getId());
        data.put("venueId", booking.getVenueId());
        data.put("status", booking.getStatusCode());

        WebSocketMessage<Map<String, Object>> message = WebSocketMessage.of(
                NotificationType.BOOKING_CANCELLED,
                data
        );

        sendToUser(booking.getBookerId(), message);
        log.info("发送预约取消通知: userId={}, bookingId={}", booking.getBookerId(), booking.getId());
    }

    public void notifyActivityStatusChanged(CommunityActivity activity) {
        Map<String, Object> data = new HashMap<>();
        data.put("activityId", activity.getId());
        data.put("title", activity.getTitle());
        data.put("status", activity.getStatusCode());

        WebSocketMessage<Map<String, Object>> message = WebSocketMessage.of(
                NotificationType.ACTIVITY_STATUS_CHANGED,
                data
        );

        sendToTopic("/topic/activity/" + activity.getId(), message);
        sendToUser(activity.getOrganizerId(), message);
        log.info("发送活动状态变更通知: activityId={}, status={}", activity.getId(), activity.getStatusCode());
    }

    public void notifyActivityCancelled(CommunityActivity activity) {
        Map<String, Object> data = new HashMap<>();
        data.put("activityId", activity.getId());
        data.put("title", activity.getTitle());
        data.put("status", activity.getStatusCode());

        WebSocketMessage<Map<String, Object>> message = WebSocketMessage.of(
                NotificationType.ACTIVITY_STATUS_CHANGED,
                data
        );

        sendToTopic("/topic/activity/" + activity.getId(), message);
        log.info("发送活动取消通知: activityId={}", activity.getId());
    }

    public void notifyRegistrationSuccess(ActivityRegistration registration) {
        Map<String, Object> data = new HashMap<>();
        data.put("registrationId", registration.getId());
        data.put("activityId", registration.getActivityId());
        data.put("participants", registration.getParticipants());
        data.put("status", registration.getStatusCode());

        WebSocketMessage<Map<String, Object>> message = WebSocketMessage.of(
                NotificationType.REGISTRATION_SUCCESS,
                data
        );

        sendToUser(registration.getUserId(), message);
        log.info("发送报名成功通知: userId={}, activityId={}", registration.getUserId(), registration.getActivityId());
    }

    public void notifyNewAnnouncement(Announcement announcement) {
        Map<String, Object> data = new HashMap<>();
        data.put("announcementId", announcement.getId());
        data.put("title", announcement.getTitle());
        data.put("targetScope", announcement.getTargetScopeCode());
        data.put("targetId", announcement.getTargetId());

        WebSocketMessage<Map<String, Object>> message = WebSocketMessage.of(
                NotificationType.NEW_ANNOUNCEMENT,
                data
        );

        if (announcement.getTargetScope() != null) {
            switch (announcement.getTargetScope()) {
                case ALL:
                    sendToTopic("/topic/announcements", message);
                    break;
                case SPECIFIC_VENUE:
                    sendToTopic("/topic/venue/" + announcement.getTargetId(), message);
                    break;
                case SPECIFIC_ACTIVITY:
                    sendToTopic("/topic/activity/" + announcement.getTargetId(), message);
                    break;
            }
        }

        log.info("发送新公告通知: announcementId={}", announcement.getId());
    }

    public void sendSystemNotice(String title, String content) {
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("content", content);

        WebSocketMessage<Map<String, Object>> message = WebSocketMessage.of(
                NotificationType.SYSTEM_NOTICE,
                data
        );

        sendToTopic("/topic/system", message);
        log.info("发送系统通知: title={}", title);
    }

    private void sendToUser(Long userId, WebSocketMessage<?> message) {
        try {
            String destination = "/user/" + userId + "/queue/notifications";
            messagingTemplate.convertAndSend(destination, message);
            log.debug("发送消息到用户: destination={}, messageType={}", destination, message.getType());
        } catch (Exception e) {
            log.warn("发送 WebSocket 消息失败: userId={}", userId, e);
        }
    }

    private void sendToTopic(String destination, WebSocketMessage<?> message) {
        try {
            messagingTemplate.convertAndSend(destination, message);
            log.debug("发送消息到主题: destination={}, messageType={}", destination, message.getType());
        } catch (Exception e) {
            log.warn("发送 WebSocket 主题消息失败: destination={}", destination, e);
        }
    }
}
