package com.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.result.Result;
import com.community.dto.activity.*;
import com.community.entity.*;
import com.community.service.*;
import com.community.vo.activity.ActivityRegistrationVO;
import com.community.vo.activity.ActivityVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final ActivityRegistrationService registrationService;
    private final ActivityFeedbackService feedbackService;

    @GetMapping
    public Result<Page<ActivityVO>> getActivityList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        Page<ActivityVO> result = activityService.getActivityList(pageNum, pageSize, category, status);
        return Result.success(result);
    }

    @GetMapping("/upcoming")
    public Result<List<ActivityVO>> getUpcomingActivities(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<ActivityVO> activities = activityService.getUpcomingActivities(limit);
        return Result.success(activities);
    }

    @GetMapping("/{id}")
    public Result<ActivityVO> getActivityDetail(
            @PathVariable Long id,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        ActivityVO activity = activityService.getActivityDetail(id, userId);
        return Result.success(activity);
    }

    @PostMapping
    public Result<CommunityActivity> createActivity(
            @Valid @RequestBody ActivityCreateDTO dto,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        CommunityActivity activity = activityService.createActivity(dto, userId);
        return Result.success(activity);
    }

    @PutMapping("/{id}")
    public Result<CommunityActivity> updateActivity(
            @PathVariable Long id,
            @Valid @RequestBody ActivityUpdateDTO dto) {
        CommunityActivity activity = activityService.updateActivity(id, dto);
        return Result.success(activity);
    }

    @DeleteMapping("/{id}")
    public Result<Void> cancelActivity(@PathVariable Long id) {
        activityService.cancelActivity(id);
        return Result.success();
    }

    @PostMapping("/{id}/register")
    public Result<ActivityRegistration> register(
            @PathVariable Long id,
            @Valid @RequestBody ActivityRegisterDTO dto,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        ActivityRegistration registration = registrationService.register(id, userId, dto.getParticipants());
        return Result.success(registration);
    }

    @PutMapping("/registrations/{id}/cancel")
    public Result<Void> cancelRegistration(
            @PathVariable Long id,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        registrationService.cancelRegistration(id, userId);
        return Result.success();
    }

    @PostMapping("/{id}/checkin")
    public Result<ActivityRegistration> checkIn(
            @PathVariable Long id,
            @Valid @RequestBody ActivityCheckInDTO dto) {
        ActivityRegistration registration = registrationService.checkIn(dto.getRegistrationId());
        return Result.success(registration);
    }

    @PostMapping("/{id}/feedback")
    public Result<ActivityFeedback> submitFeedback(
            @PathVariable Long id,
            @Valid @RequestBody ActivityFeedbackDTO dto,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        ActivityFeedback feedback = feedbackService.submitFeedback(id, userId, dto.getRating(), dto.getContent());
        return Result.success(feedback);
    }

    @GetMapping("/{id}/registrations")
    public Result<List<ActivityRegistrationVO>> getRegistrations(@PathVariable Long id) {
        List<ActivityRegistrationVO> registrations = registrationService.getRegistrationsByActivity(id);
        return Result.success(registrations);
    }

    @GetMapping("/{id}/registrations/export")
    public void exportRegistrations(@PathVariable Long id, HttpServletResponse response) {
        registrationService.exportRegistrations(id, response);
    }

    @GetMapping("/my")
    public Result<List<ActivityVO>> getMyActivities(
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        List<ActivityVO> activities = activityService.getMyActivities(userId);
        return Result.success(activities);
    }

    @GetMapping("/my-registrations")
    public Result<List<ActivityRegistrationVO>> getMyRegistrations(
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        List<ActivityRegistrationVO> registrations = registrationService.getMyRegistrations(userId);
        return Result.success(registrations);
    }
}
