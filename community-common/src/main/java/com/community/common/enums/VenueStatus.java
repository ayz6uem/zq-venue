package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VenueStatus {

    AVAILABLE("AVAILABLE", "可预约"),
    MAINTENANCE("MAINTENANCE", "维护中"),
    CLOSED("CLOSED", "已关闭");

    private final String code;
    private final String desc;

    public static VenueStatus getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (VenueStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
