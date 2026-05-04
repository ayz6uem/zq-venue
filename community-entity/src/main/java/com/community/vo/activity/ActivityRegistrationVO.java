package com.community.vo.activity;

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
public class ActivityRegistrationVO {

    private Long id;
    private Long activityId;
    private String activityTitle;
    private Long userId;
    private String userName;
    private String userPhone;
    private Integer participants;
    private ActivityRegistrationStatus status;
    private LocalDateTime registeredAt;
    private LocalDateTime checkInAt;
}
