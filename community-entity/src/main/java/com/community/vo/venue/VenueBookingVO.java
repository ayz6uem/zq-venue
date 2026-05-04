package com.community.vo.venue;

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
public class VenueBookingVO {

    private Long id;
    private Long venueId;
    private String venueName;
    private Long bookerId;
    private String bookerName;
    private String purpose;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer attendeeCount;
    private VenueBookingStatus status;
    private BigDecimal fee;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private Boolean canCancel;
}
