package com.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.community.common.enums.VenueStatus;
import com.community.common.enums.VenueType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("venue")
public class Venue {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    @TableField("type")
    private String typeCode;

    @TableField(exist = false)
    private VenueType type;

    private String location;

    private Integer capacity;

    private String facilities;

    private String images;

    private BigDecimal hourlyFee;

    @TableField("status")
    private String statusCode;

    @TableField(exist = false)
    private VenueStatus status;

    private LocalTime openTime;

    private LocalTime closeTime;

    private String contactName;

    private String contactPhone;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public VenueType getType() {
        if (this.type == null && this.typeCode != null) {
            this.type = VenueType.getByCode(this.typeCode);
        }
        return this.type;
    }

    public void setType(VenueType type) {
        this.type = type;
        if (type != null) {
            this.typeCode = type.getCode();
        }
    }

    public VenueStatus getStatus() {
        if (this.status == null && this.statusCode != null) {
            this.status = VenueStatus.getByCode(this.statusCode);
        }
        return this.status;
    }

    public void setStatus(VenueStatus status) {
        this.status = status;
        if (status != null) {
            this.statusCode = status.getCode();
        }
    }
}
