package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.constant.CommonConstants;
import com.community.common.enums.ActivityStatus;
import com.community.common.enums.OrganizerType;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.common.util.CommonUtils;
import com.community.dto.activity.ActivityCreateDTO;
import com.community.dto.activity.ActivityUpdateDTO;
import com.community.entity.CommunityActivity;
import com.community.entity.Venue;
import com.community.mapper.ActivityMapper;
import com.community.mapper.ActivityRegistrationMapper;
import com.community.mapper.VenueMapper;
import com.community.vo.activity.ActivityVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMapper activityMapper;
    private final ActivityRegistrationMapper registrationMapper;
    private final VenueMapper venueMapper;
    private final ActivityRegistrationService registrationService;
    private final WebSocketNotificationService notificationService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommunityActivity createActivity(ActivityCreateDTO dto, Long organizerId) {
        if (dto.getVenueId() != null) {
            Venue venue = venueMapper.selectById(dto.getVenueId());
            if (venue == null) {
                throw new BusinessException(ResultCode.VENUE_NOT_FOUND);
            }
        }

        if (dto.getStartTime().isAfter(dto.getEndTime())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "开始时间必须早于结束时间");
        }

        CommunityActivity activity = CommunityActivity.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .coverImage(dto.getCoverImage())
                .venueId(dto.getVenueId())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .maxParticipants(dto.getMaxParticipants())
                .currentParticipants(0)
                .organizerId(organizerId)
                .organizerType(dto.getOrganizerType() != null ? dto.getOrganizerType() : OrganizerType.RESIDENT)
                .status(ActivityStatus.DRAFT)
                .build();

        if (!CollectionUtils.isEmpty(dto.getTags())) {
            activity.setTags(CommonUtils.toJson(dto.getTags()));
        }

        activityMapper.insert(activity);
        log.info("创建活动成功: id={}, title={}", activity.getId(), activity.getTitle());

        return activity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "activity", key = "#id")
    public CommunityActivity updateActivity(Long id, ActivityUpdateDTO dto) {
        CommunityActivity activity = getById(id);

        if (StringUtils.hasText(dto.getTitle())) {
            activity.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            activity.setDescription(dto.getDescription());
        }
        if (dto.getCategory() != null) {
            activity.setCategory(dto.getCategory());
        }
        if (dto.getCoverImage() != null) {
            activity.setCoverImage(dto.getCoverImage());
        }
        if (dto.getVenueId() != null) {
            activity.setVenueId(dto.getVenueId());
        }
        if (dto.getStartTime() != null) {
            activity.setStartTime(dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            activity.setEndTime(dto.getEndTime());
        }
        if (dto.getMaxParticipants() != null) {
            activity.setMaxParticipants(dto.getMaxParticipants());
        }
        if (!CollectionUtils.isEmpty(dto.getTags())) {
            activity.setTags(CommonUtils.toJson(dto.getTags()));
        }
        if (dto.getStatus() != null) {
            activity.setStatus(dto.getStatus());
        }

        activityMapper.updateById(activity);
        log.info("更新活动成功: id={}", id);

        notificationService.notifyActivityStatusChanged(activity);

        return activity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "activity", key = "#id")
    public void cancelActivity(Long id) {
        CommunityActivity activity = getById(id);

        if (!activity.getStatus().canCancel()) {
            throw new BusinessException(ResultCode.BOOKING_STATUS_INVALID, "当前状态不可取消");
        }

        activity.setStatus(ActivityStatus.CANCELLED);
        activityMapper.updateById(activity);
        log.info("取消活动成功: id={}", id);

        registrationService.cancelAllRegistrationsForActivity(id);

        notificationService.notifyActivityCancelled(activity);
    }

    @Override
    public CommunityActivity getById(Long id) {
        CommunityActivity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        return activity;
    }

    @Override
    @Cacheable(value = "activity", key = "#id")
    public ActivityVO getActivityDetail(Long id, Long userId) {
        CommunityActivity activity = getById(id);
        return toActivityVO(activity, userId);
    }

    @Override
    public Page<ActivityVO> getActivityList(Integer pageNum, Integer pageSize, String category, String status) {
        if (pageNum == null || pageNum < 1) {
            pageNum = CommonConstants.DEFAULT_PAGE_NUM;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = CommonConstants.DEFAULT_PAGE_SIZE;
        }

        Page<CommunityActivity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CommunityActivity> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(category)) {
            wrapper.eq(CommunityActivity::getCategoryCode, category);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(CommunityActivity::getStatusCode, status);
        }
        wrapper.orderByDesc(CommunityActivity::getCreatedAt);

        Page<CommunityActivity> activityPage = activityMapper.selectPage(page, wrapper);

        List<ActivityVO> voList = new ArrayList<>();
        for (CommunityActivity activity : activityPage.getRecords()) {
            voList.add(toActivityVO(activity, null));
        }

        Page<ActivityVO> voPage = new Page<>(pageNum, pageSize, activityPage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<ActivityVO> getUpcomingActivities(Integer limit) {
        if (limit == null || limit < 1) {
            limit = 10;
        }

        List<CommunityActivity> activities = activityMapper.findUpcomingActivities(limit);

        List<ActivityVO> voList = new ArrayList<>();
        for (CommunityActivity activity : activities) {
            voList.add(toActivityVO(activity, null));
        }
        return voList;
    }

    @Override
    public List<ActivityVO> getMyActivities(Long organizerId) {
        List<CommunityActivity> activities = activityMapper.findByOrganizerId(organizerId);

        List<ActivityVO> voList = new ArrayList<>();
        for (CommunityActivity activity : activities) {
            voList.add(toActivityVO(activity, null));
        }
        return voList;
    }

    @Override
    public void updateActivityStatus(CommunityActivity activity) {
        LocalDateTime now = LocalDateTime.now();
        ActivityStatus currentStatus = activity.getStatus();

        if (ActivityStatus.CANCELLED.equals(currentStatus) || ActivityStatus.COMPLETED.equals(currentStatus)) {
            return;
        }

        ActivityStatus newStatus = currentStatus;

        if (ActivityStatus.PUBLISHED.equals(currentStatus)) {
            if (now.isAfter(activity.getStartTime().minusHours(24))) {
                newStatus = ActivityStatus.REGISTRATION_OPEN;
            }
        } else if (ActivityStatus.REGISTRATION_OPEN.equals(currentStatus)) {
            if (now.isAfter(activity.getStartTime())) {
                newStatus = ActivityStatus.ONGOING;
            }
        } else if (ActivityStatus.ONGOING.equals(currentStatus)) {
            if (now.isAfter(activity.getEndTime())) {
                newStatus = ActivityStatus.COMPLETED;
            }
        }

        if (!newStatus.equals(currentStatus)) {
            activity.setStatus(newStatus);
            activityMapper.updateById(activity);
            log.info("活动状态变更: id={}, from={}, to={}", activity.getId(), currentStatus, newStatus);
            notificationService.notifyActivityStatusChanged(activity);
        }
    }

    private ActivityVO toActivityVO(CommunityActivity activity, Long userId) {
        List<String> tags = parseJsonArray(activity.getTags());
        String venueName = null;
        if (activity.getVenueId() != null) {
            Venue venue = venueMapper.selectById(activity.getVenueId());
            if (venue != null) {
                venueName = venue.getName();
            }
        }

        boolean canRegister = activity.getStatus() != null && activity.getStatus().canRegister();
        boolean hasRegistered = false;
        if (userId != null) {
            hasRegistered = registrationMapper.findByActivityIdAndUserId(activity.getId(), userId).isPresent();
        }

        Long timeLeftSeconds = null;
        LocalDateTime now = LocalDateTime.now();
        if (activity.getStartTime() != null && now.isBefore(activity.getStartTime())) {
            timeLeftSeconds = Duration.between(now, activity.getStartTime()).getSeconds();
        }

        return ActivityVO.builder()
                .id(activity.getId())
                .title(activity.getTitle())
                .description(activity.getDescription())
                .category(activity.getCategory())
                .coverImage(activity.getCoverImage())
                .venueId(activity.getVenueId())
                .venueName(venueName)
                .startTime(activity.getStartTime())
                .endTime(activity.getEndTime())
                .maxParticipants(activity.getMaxParticipants())
                .currentParticipants(activity.getCurrentParticipants())
                .organizerId(activity.getOrganizerId())
                .organizerType(activity.getOrganizerType())
                .status(activity.getStatus())
                .tags(tags)
                .createdAt(activity.getCreatedAt())
                .canRegister(canRegister)
                .hasRegistered(hasRegistered)
                .timeLeftSeconds(timeLeftSeconds)
                .build();
    }

    private List<String> parseJsonArray(String json) {
        if (!StringUtils.hasText(json)) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.warn("解析JSON数组失败: {}", json, e);
            return List.of();
        }
    }
}
