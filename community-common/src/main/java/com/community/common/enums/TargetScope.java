package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TargetScope {

    ALL("ALL", "全体居民"),
    SPECIFIC_VENUE("SPECIFIC_VENUE", "指定场地"),
    SPECIFIC_ACTIVITY("SPECIFIC_ACTIVITY", "指定活动");

    private final String code;
    private final String desc;

    public static TargetScope getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (TargetScope scope : values()) {
            if (scope.getCode().equals(code)) {
                return scope;
            }
        }
        return null;
    }
}
