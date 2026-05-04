package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NotificationType {

    NEW_ACTIVITY("NEW_ACTIVITY", "新活动发布"),
    ACTIVITY_STATUS_CHANGED("ACTIVITY_STATUS_CHANGED", "活动状态变更"),
    REGISTRATION_SUCCESS("REGISTRATION_SUCCESS", "报名成功"),
    REGISTRATION_CANCELLED("REGISTRATION_CANCELLED", "报名取消"),
    BOOKING_CONFIRMED("BOOKING_CONFIRMED", "预约已确认"),
    BOOKING_CANCELLED("BOOKING_CANCELLED", "预约已取消"),
    BOOKING_REMINDER("BOOKING_REMINDER", "预约提醒"),
    ACTIVITY_REMINDER("ACTIVITY_REMINDER", "活动提醒"),
    NEW_ANNOUNCEMENT("NEW_ANNOUNCEMENT", "新公告"),
    SYSTEM_NOTICE("SYSTEM_NOTICE", "系统通知");

    private final String code;
    private final String desc;

    public static NotificationType getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (NotificationType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
