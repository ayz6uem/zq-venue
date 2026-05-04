package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VenueType {

    HALL("HALL", "多功能厅"),
    MEETING_ROOM("MEETING_ROOM", "会议室"),
    OUTDOOR_FIELD("OUTDOOR_FIELD", "户外场地"),
    SPORTS_COURT("SPORTS_COURT", "运动球场"),
    KITCHEN("KITCHEN", "共享厨房"),
    GARDEN("GARDEN", "花园露台");

    private final String code;
    private final String desc;

    public static VenueType getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (VenueType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
