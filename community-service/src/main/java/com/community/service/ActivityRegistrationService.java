package com.community.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.enums.ActivityRegistrationStatus;
import com.community.common.enums.ActivityStatus;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.entity.ActivityRegistration;
import com.community.entity.CommunityActivity;
import com.community.entity.CommunityMember;
import com.community.excel.RegistrationExcelData;
import com.community.mapper.ActivityRegistrationMapper;
import com.community.mapper.ActivityMapper;
import com.community.mapper.CommunityMemberMapper;
import com.community.vo.activity.ActivityRegistrationVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityRegistrationService {

    private final ActivityRegistrationMapper registrationMapper;
    private final ActivityMapper activityMapper;
    private final CommunityMemberMapper memberMapper;
    private final WebSocketNotificationService notificationService;

    @Transactional(rollbackFor = Exception.class)
    public ActivityRegistration register(Long activityId, Long userId, Integer participants) {
        CommunityActivity activity = getActivityById(activityId);

        if (!activity.getStatus().canRegister()) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_OPEN);
        }

        if (registrationMapper.findByActivityIdAndUserId(activityId, userId).isPresent()) {
            throw new BusinessException(ResultCode.ACTIVITY_ALREADY_REGISTERED);
        }

        int currentParticipants = activity.getCurrentParticipants() != null ? activity.getCurrentParticipants() : 0;
        int newTotal = currentParticipants + participants;

        if (newTotal > activity.getMaxParticipants()) {
            throw new BusinessException(ResultCode.ACTIVITY_FULL);
        }

        ActivityRegistration registration = ActivityRegistration.builder()
                .activityId(activityId)
                .userId(userId)
                .participants(participants)
                .status(ActivityRegistrationStatus.REGISTERED)
                .registeredAt(LocalDateTime.now())
                .build();

        registrationMapper.insert(registration);

        activityMapper.incrementParticipants(activityId, participants);

        log.info("活动报名成功: activityId={}, userId={}, participants={}", activityId, userId, participants);

        notificationService.notifyRegistrationSuccess(registration);

        return registration;
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelRegistration(Long registrationId, Long userId) {
        ActivityRegistration registration = getById(registrationId);

        if (!registration.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        if (ActivityRegistrationStatus.CANCELLED.equals(registration.getStatus())) {
            throw new BusinessException(ResultCode.BOOKING_STATUS_INVALID, "报名已取消");
        }

        registration.setStatus(ActivityRegistrationStatus.CANCELLED);
        registrationMapper.updateById(registration);

        activityMapper.decrementParticipants(registration.getActivityId(), registration.getParticipants());

        log.info("取消活动报名成功: registrationId={}", registrationId);
    }

    @Transactional(rollbackFor = Exception.class)
    public ActivityRegistration checkIn(Long registrationId) {
        ActivityRegistration registration = getById(registrationId);

        if (!ActivityRegistrationStatus.REGISTERED.equals(registration.getStatus())) {
            throw new BusinessException(ResultCode.BOOKING_STATUS_INVALID, "当前状态不可签到");
        }

        registration.setStatus(ActivityRegistrationStatus.CHECKED_IN);
        registration.setCheckInAt(LocalDateTime.now());
        registrationMapper.updateById(registration);

        log.info("活动签到成功: registrationId={}", registrationId);
        return registration;
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelAllRegistrationsForActivity(Long activityId) {
        List<ActivityRegistration> registrations = registrationMapper.findByActivityId(activityId);

        for (ActivityRegistration registration : registrations) {
            if (!ActivityRegistrationStatus.CANCELLED.equals(registration.getStatus())) {
                registration.setStatus(ActivityRegistrationStatus.CANCELLED);
                registrationMapper.updateById(registration);
                log.info("取消活动报名: registrationId={}, activityId={}", registration.getId(), activityId);
            }
        }
    }

    public ActivityRegistration getById(Long registrationId) {
        ActivityRegistration registration = registrationMapper.selectById(registrationId);
        if (registration == null) {
            throw new BusinessException(ResultCode.REGISTRATION_NOT_FOUND);
        }
        return registration;
    }

    public List<ActivityRegistrationVO> getRegistrationsByActivity(Long activityId) {
        List<ActivityRegistration> registrations = registrationMapper.findByActivityId(activityId);

        List<ActivityRegistrationVO> voList = new ArrayList<>();
        for (ActivityRegistration registration : registrations) {
            voList.add(toRegistrationVO(registration));
        }
        return voList;
    }

    public List<ActivityRegistrationVO> getMyRegistrations(Long userId) {
        List<ActivityRegistration> registrations = registrationMapper.findByUserId(userId);

        List<ActivityRegistrationVO> voList = new ArrayList<>();
        for (ActivityRegistration registration : registrations) {
            voList.add(toRegistrationVO(registration));
        }
        return voList;
    }

    public void exportRegistrations(Long activityId, HttpServletResponse response) {
        CommunityActivity activity = getActivityById(activityId);
        List<ActivityRegistration> registrations = registrationMapper.findByActivityId(activityId);

        List<RegistrationExcelData> dataList = new ArrayList<>();
        int index = 1;
        for (ActivityRegistration registration : registrations) {
            CommunityMember member = memberMapper.findByUserId(registration.getUserId()).orElse(null);

            RegistrationExcelData data = RegistrationExcelData.builder()
                    .index(index++)
                    .name(member != null ? member.getName() : "未知用户")
                    .phone(member != null ? member.getPhone() : "")
                    .buildingUnit(member != null ? (member.getBuildingId() + "号楼" + member.getUnitNo() + "单元") : "")
                    .participants(registration.getParticipants())
                    .status(registration.getStatus() != null ? registration.getStatus().getDesc() : "")
                    .registeredAt(registration.getRegisteredAt() != null ?
                            registration.getRegisteredAt().toString() : "")
                    .checkInAt(registration.getCheckInAt() != null ?
                            registration.getCheckInAt().toString() : "")
                    .build();

            dataList.add(data);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode(activity.getTitle() + "_报名名单", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        try {
            EasyExcel.write(response.getOutputStream(), RegistrationExcelData.class)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("报名名单")
                    .doWrite(dataList);
        } catch (IOException e) {
            log.error("导出报名名单失败", e);
            throw new BusinessException("导出失败");
        }
    }

    private CommunityActivity getActivityById(Long activityId) {
        CommunityActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException(ResultCode.ACTIVITY_NOT_FOUND);
        }
        return activity;
    }

    private ActivityRegistrationVO toRegistrationVO(ActivityRegistration registration) {
        CommunityActivity activity = activityMapper.selectById(registration.getActivityId());
        CommunityMember member = memberMapper.findByUserId(registration.getUserId()).orElse(null);

        return ActivityRegistrationVO.builder()
                .id(registration.getId())
                .activityId(registration.getActivityId())
                .activityTitle(activity != null ? activity.getTitle() : "未知活动")
                .userId(registration.getUserId())
                .userName(member != null ? member.getName() : "未知用户")
                .userPhone(member != null ? member.getPhone() : "")
                .participants(registration.getParticipants())
                .status(registration.getStatus())
                .registeredAt(registration.getRegisteredAt())
                .checkInAt(registration.getCheckInAt())
                .build();
    }
}
