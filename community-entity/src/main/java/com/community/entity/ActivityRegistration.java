package com.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.community.common.enums.ActivityRegistrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("activity_registration")
public class ActivityRegistration {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long activityId;

    private Long userId;

    private Integer participants;

    @TableField("status")
    private String statusCode;

    @TableField(exist = false)
    private ActivityRegistrationStatus status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime registeredAt;

    private LocalDateTime checkInAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public ActivityRegistrationStatus getStatus() {
        if (this.status == null && this.statusCode != null) {
            this.status = ActivityRegistrationStatus.getByCode(this.statusCode);
        }
        return this.status;
    }

    public void setStatus(ActivityRegistrationStatus status) {
        this.status = status;
        if (status != null) {
            this.statusCode = status.getCode();
        }
    }
}
