package com.community.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MemberRole {

    RESIDENT("RESIDENT", "普通居民"),
    VOLUNTEER("VOLUNTEER", "志愿者"),
    ADMIN("ADMIN", "管理员");

    private final String code;
    private final String desc;

    public static MemberRole getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (MemberRole role : values()) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }
        return null;
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }

    public boolean isVolunteerOrAbove() {
        return this == VOLUNTEER || this == ADMIN;
    }
}
