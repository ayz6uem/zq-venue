package com.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.community.common.enums.TargetScope;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("announcement")
public class Announcement {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String title;

    private String content;

    @TableField("target_scope")
    private String targetScopeCode;

    @TableField(exist = false)
    private TargetScope targetScope;

    private Long targetId;

    private LocalDateTime publishedAt;

    private LocalDateTime expiresAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public TargetScope getTargetScope() {
        if (this.targetScope == null && this.targetScopeCode != null) {
            this.targetScope = TargetScope.getByCode(this.targetScopeCode);
        }
        return this.targetScope;
    }

    public void setTargetScope(TargetScope targetScope) {
        this.targetScope = targetScope;
        if (targetScope != null) {
            this.targetScopeCode = targetScope.getCode();
        }
    }
}
