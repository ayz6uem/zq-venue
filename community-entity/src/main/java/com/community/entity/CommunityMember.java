package com.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.community.common.enums.MemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("community_member")
public class CommunityMember {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String name;

    private String phone;

    private Long buildingId;

    private String unitNo;

    @TableField("role")
    private String roleCode;

    @TableField(exist = false)
    private MemberRole role;

    private Boolean verified;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public MemberRole getRole() {
        if (this.role == null && this.roleCode != null) {
            this.role = MemberRole.getByCode(this.roleCode);
        }
        return this.role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
        if (role != null) {
            this.roleCode = role.getCode();
        }
    }
}
