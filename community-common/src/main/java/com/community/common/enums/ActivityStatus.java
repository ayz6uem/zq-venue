package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActivityStatus {

    DRAFT("DRAFT", "草稿"),
    PUBLISHED("PUBLISHED", "已发布"),
    REGISTRATION_OPEN("REGISTRATION_OPEN", "报名中"),
    ONGOING("ONGOING", "进行中"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消");

    private final String code;
    private final String desc;

    public static ActivityStatus getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ActivityStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    public boolean canRegister() {
        return this == REGISTRATION_OPEN;
    }

    public boolean canCancel() {
        return this == DRAFT || this == PUBLISHED || this == REGISTRATION_OPEN;
    }
}
