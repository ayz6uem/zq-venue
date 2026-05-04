package com.community.dto.venue;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VenueAvailabilityDTO {

    private Long venueId;
    private LocalDate date;
    private List<TimeSlotDTO> timeSlots;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSlotDTO {
        private String startTime;
        private String endTime;
        private TimeSlotStatus status;
        private Long bookingId;
    }

    public enum TimeSlotStatus {
        AVAILABLE("可用", "green"),
        BOOKED("已预约", "gray"),
        UNAVAILABLE("不可用", "red");

        private final String desc;
        private final String color;

        TimeSlotStatus(String desc, String color) {
            this.desc = desc;
            this.color = color;
        }

        public String getDesc() {
            return desc;
        }

        public String getColor() {
            return color;
        }
    }
}
