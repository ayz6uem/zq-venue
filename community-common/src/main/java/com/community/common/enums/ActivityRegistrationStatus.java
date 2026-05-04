package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActivityRegistrationStatus {

    REGISTERED("REGISTERED", "已报名"),
    CHECKED_IN("CHECKED_IN", "已签到"),
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String desc;

    public static ActivityRegistrationStatus getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ActivityRegistrationStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
