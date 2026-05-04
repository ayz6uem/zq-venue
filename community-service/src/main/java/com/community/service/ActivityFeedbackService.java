package com.community.service;

import com.community.common.enums.ActivityRegistrationStatus;
import com.community.common.enums.ActivityStatus;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.entity.ActivityFeedback;
import com.community.entity.ActivityRegistration;
import com.community.entity.CommunityActivity;
import com.community.mapper.ActivityFeedbackMapper;
import com.community.mapper.ActivityRegistrationMapper;
import com.community.mapper.ActivityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityFeedbackService {

    private final ActivityFeedbackMapper feedbackMapper;
    private final ActivityMapper activityMapper;
    private final ActivityRegistrationMapper registrationMapper;

    @Transactional(rollbackFor = Exception.class)
    public ActivityFeedback submitFeedback(Long activityId, Long userId, Integer rating, String content) {
        CommunityActivity activity = getActivityById(activityId);

        if (!ActivityStatus.COMPLETED.equals(activity.getStatus())) {
            throw new BusinessException(ResultCode.BOOKING_STATUS_INVALID, "活动未结束，无法提交反馈");
        }

        ActivityRegistration registration = registrationMapper
                .findByActivityIdAndUserId(activityId, userId)
                .orElseThrow(() -> new BusinessException(ResultCode.REGISTRATION_NOT_FOUND, "您未报名该活动"));

        if (!ActivityRegistrationStatus.CHECKED_IN.equals(registration.getStatus())) {
            throw new BusinessException(ResultCode.BOOKING_STATUS_INVALID, "您未参加该活动，无法提交反馈");
        }

        if (feedbackMapper.findByActivityIdAndUserId(activityId, userId).isPresent()) {
            throw new BusinessException(ResultCode.BOOKING_STATUS_INVALID, "您已提交过反馈");
        }

        if (rating < 1 || rating > 5) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "评分必须在1-5分之间");
        }

        ActivityFeedback feedback = ActivityFeedback.builder()
                .activityId(activityId)
                .userId(userId)
                .rating(rating)
                .content(content)
                .createdAt(LocalDateTime.now())
                .build();

        feedbackMapper.insert(feedback);
        log.info("提交活动反馈成功: activityId={}, userId={}, rating={}", activityId, userId, rating);

        return feedback;
    }

    public List<ActivityFeedback> getFeedbackByActivity(Long activityId) {
        return feedbackMapper.findByActivityId(activityId);
    }

    public Double getAverageRating(Long activityId) {
        return feedbackMapper.calculateAverageRating(activityId);
    }

    public Long getFeedbackCount(Long activityId) {
        return feedbackMapper.countByActivityId(activityId);
    }

    private CommunityActivity getActivityById(Long activityId) {
        CommunityActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        return activity;
    }
}
