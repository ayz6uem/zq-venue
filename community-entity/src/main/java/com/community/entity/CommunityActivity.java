package com.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.community.common.enums.ActivityCategory;
import com.community.common.enums.ActivityStatus;
import com.community.common.enums.OrganizerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("community_activity")
public class CommunityActivity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String title;

    private String description;

    @TableField("category")
    private String categoryCode;

    @TableField(exist = false)
    private ActivityCategory category;

    private String coverImage;

    private Long venueId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer maxParticipants;

    private Integer currentParticipants;

    private Long organizerId;

    @TableField("organizer_type")
    private String organizerTypeCode;

    @TableField(exist = false)
    private OrganizerType organizerType;

    @TableField("status")
    private String statusCode;

    @TableField(exist = false)
    private ActivityStatus status;

    private String tags;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public ActivityCategory getCategory() {
        if (this.category == null && this.categoryCode != null) {
            this.category = ActivityCategory.getByCode(this.categoryCode);
        }
        return this.category;
    }

    public void setCategory(ActivityCategory category) {
        this.category = category;
        if (category != null) {
            this.categoryCode = category.getCode();
        }
    }

    public OrganizerType getOrganizerType() {
        if (this.organizerType == null && this.organizerTypeCode != null) {
            this.organizerType = OrganizerType.getByCode(this.organizerTypeCode);
        }
        return this.organizerType;
    }

    public void setOrganizerType(OrganizerType organizerType) {
        this.organizerType = organizerType;
        if (organizerType != null) {
            this.organizerTypeCode = organizerType.getCode();
        }
    }

    public ActivityStatus getStatus() {
        if (this.status == null && this.statusCode != null) {
            this.status = ActivityStatus.getByCode(this.statusCode);
        }
        return this.status;
    }

    public void setStatus(ActivityStatus status) {
        this.status = status;
        if (status != null) {
            this.statusCode = status.getCode();
        }
    }
}
