package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrganizerType {

    COMMUNITY("COMMUNITY", "社区居委会"),
    RESIDENT("RESIDENT", "居民发起"),
    MERCHANT("MERCHANT", "商家合作");

    private final String code;
    private final String desc;

    public static OrganizerType getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (OrganizerType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }

    public boolean needsReview() {
        return this == RESIDENT;
    }
}
