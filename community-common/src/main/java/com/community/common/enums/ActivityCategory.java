package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActivityCategory {

    CULTURAL("CULTURAL", "文化艺术"),
    SPORTS("SPORTS", "体育运动"),
    EDUCATIONAL("EDUCATIONAL", "教育培训"),
    SOCIAL("SOCIAL", "社交联谊"),
    VOLUNTEER("VOLUNTEER", "志愿服务"),
    CHILDREN("CHILDREN", "儿童活动"),
    SENIOR("SENIOR", "老年活动");

    private final String code;
    private final String desc;

    public static ActivityCategory getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (ActivityCategory category : values()) {
            if (category.getCode().equals(code)) {
                return category;
            }
        }
        return null;
    }
}
