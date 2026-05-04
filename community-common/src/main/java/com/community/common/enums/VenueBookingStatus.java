package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VenueBookingStatus {

    PENDING("PENDING", "待确认"),
    CONFIRMED("CONFIRMED", "已确认"),
    CANCELLED("CANCELLED", "已取消"),
    COMPLETED("COMPLETED", "已完成"),
    NO_SHOW("NO_SHOW", "未到场");

    private final String code;
    private final String desc;

    public static VenueBookingStatus getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (VenueBookingStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    public boolean canCancel() {
        return this == PENDING || this == CONFIRMED;
    }

    public boolean canConfirm() {
        return this == PENDING;
    }
}
