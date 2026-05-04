package com.community.dto.activity;

import com.community.common.enums.ActivityCategory;
import com.community.common.enums.ActivityStatus;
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
public class ActivityUpdateDTO {

    private String title;

    private String description;

    private ActivityCategory category;

    private String coverImage;

    private Long venueId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer maxParticipants;

    private List<String> tags;

    private ActivityStatus status;
}
