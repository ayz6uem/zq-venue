package com.community.vo.activity;

import com.community.common.enums.ActivityCategory;
import com.community.common.enums.ActivityStatus;
import com.community.common.enums.OrganizerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityVO {

    private Long id;
    private String title;
    private String description;
    private ActivityCategory category;
    private String coverImage;
    private Long venueId;
    private String venueName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Long organizerId;
    private String organizerName;
    private OrganizerType organizerType;
    private ActivityStatus status;
    private List<String> tags;
    private LocalDateTime createdAt;
    private Boolean canRegister;
    private Boolean hasRegistered;
    private Long timeLeftSeconds;
}
