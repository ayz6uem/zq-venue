package com.community.dto.activity;

import com.community.common.enums.ActivityCategory;
import com.community.common.enums.OrganizerType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ActivityCreateDTO {

    @NotBlank(message = "活动标题不能为空")
    private String title;

    private String description;

    @NotNull(message = "活动分类不能为空")
    private ActivityCategory category;

    private String coverImage;

    private Long venueId;

    @NotNull(message = "开始时间不能为空")
    @Future(message = "开始时间必须是未来时间")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @NotNull(message = "人数上限不能为空")
    private Integer maxParticipants;

    private Long organizerId;

    private OrganizerType organizerType;

    private List<String> tags;
}
