package com.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.community.common.enums.VenueBookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("venue_booking")
public class VenueBooking {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long venueId;

    private Long bookerId;

    private String purpose;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer attendeeCount;

    @TableField("status")
    private String statusCode;

    @TableField(exist = false)
    private VenueBookingStatus status;

    private BigDecimal fee;

    private LocalDateTime paidAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public VenueBookingStatus getStatus() {
        if (this.status == null && this.statusCode != null) {
            this.status = VenueBookingStatus.getByCode(this.statusCode);
        }
        return this.status;
    }

    public void setStatus(VenueBookingStatus status) {
        this.status = status;
        if (status != null) {
            this.statusCode = status.getCode();
        }
    }
}
