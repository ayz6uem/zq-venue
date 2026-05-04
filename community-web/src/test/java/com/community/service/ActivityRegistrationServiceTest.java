package com.community.service;

import com.community.common.enums.ActivityRegistrationStatus;
import com.community.common.enums.ActivityStatus;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.entity.ActivityRegistration;
import com.community.entity.CommunityActivity;
import com.community.mapper.ActivityRegistrationMapper;
import com.community.mapper.ActivityMapper;
import com.community.mapper.CommunityMemberMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
class ActivityRegistrationServiceTest {

    @Mock
    private ActivityRegistrationMapper registrationMapper;

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private CommunityMemberMapper memberMapper;

    @Mock
    private WebSocketNotificationService notificationService;

    @InjectMocks
    private ActivityRegistrationService registrationService;

    private CommunityActivity activity;
    private ActivityRegistration registration;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();

        activity = CommunityActivity.builder()
                .id(1L)
                .title("测试活动")
                .maxParticipants(100)
                .currentParticipants(50)
                .status(ActivityStatus.REGISTRATION_OPEN)
                .startTime(now.plusDays(1))
                .endTime(now.plusDays(1).plusHours(2))
                .build();

        registration = ActivityRegistration.builder()
                .id(1L)
                .activityId(1L)
                .userId(1L)
                .participants(2)
                .status(ActivityRegistrationStatus.REGISTERED)
                .registeredAt(now)
                .build();
    }

    @Test
    @DisplayName("测试活动报名 - 成功")
    void testRegister_Success() {
        when(activityMapper.selectById(1L)).thenReturn(activity);
        when(registrationMapper.findByActivityIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());
        when(registrationMapper.insert(any())).thenReturn(1);
        when(activityMapper.incrementParticipants(1L, 2)).thenReturn(1);

        ActivityRegistration result = registrationService.register(1L, 1L, 2);

        assertNotNull(result);
        assertEquals(ActivityRegistrationStatus.REGISTERED, result.getStatus());
        assertEquals(2, result.getParticipants());
    }

    @Test
    @DisplayName("测试活动报名 - 人数已满")
    void testRegister_Full() {
        activity.setCurrentParticipants(99);
        activity.setMaxParticipants(100);

        when(activityMapper.selectById(1L)).thenReturn(activity);
        when(registrationMapper.findByActivityIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class, () ->
                registrationService.register(1L, 1L, 2)
        );

        assertEquals(ResultCode.ACTIVITY_FULL.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试活动报名 - 重复报名")
    void testRegister_AlreadyRegistered() {
        when(activityMapper.selectById(1L)).thenReturn(activity);
        when(registrationMapper.findByActivityIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(registration));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                registrationService.register(1L, 1L, 1)
        );

        assertEquals(ResultCode.ACTIVITY_ALREADY_REGISTERED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试活动报名 - 活动未开放")
    void testRegister_NotOpen() {
        activity.setStatus(ActivityStatus.DRAFT);

        when(activityMapper.selectById(1L)).thenReturn(activity);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                registrationService.register(1L, 1L, 1)
        );

        assertEquals(ResultCode.ACTIVITY_NOT_OPEN.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试取消报名 - 成功")
    void testCancelRegistration_Success() {
        when(registrationMapper.selectById(1L)).thenReturn(registration);
        when(registrationMapper.updateById(any())).thenReturn(1);
        when(activityMapper.decrementParticipants(1L, 2)).thenReturn(1);

        assertDoesNotThrow(() ->
                registrationService.cancelRegistration(1L, 1L)
        );

        verify(registrationMapper, times(1)).updateById(any());
    }

    @Test
    @DisplayName("测试取消报名 - 非报名人不可取消")
    void testCancelRegistration_NotRegistrant() {
        when(registrationMapper.selectById(1L)).thenReturn(registration);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                registrationService.cancelRegistration(1L, 2L)
        );

        assertEquals(ResultCode.FORBIDDEN.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试取消报名 - 已取消状态")
    void testCancelRegistration_AlreadyCancelled() {
        registration.setStatus(ActivityRegistrationStatus.CANCELLED);

        when(registrationMapper.selectById(1L)).thenReturn(registration);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                registrationService.cancelRegistration(1L, 1L)
        );

        assertEquals(ResultCode.BOOKING_STATUS_INVALID.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试签到 - 成功")
    void testCheckIn_Success() {
        when(registrationMapper.selectById(1L)).thenReturn(registration);
        when(registrationMapper.updateById(any())).thenReturn(1);

        ActivityRegistration result = registrationService.checkIn(1L);

        assertEquals(ActivityRegistrationStatus.CHECKED_IN, result.getStatus());
        assertNotNull(result.getCheckInAt());
    }

    @Test
    @DisplayName("测试签到 - 状态不可签到")
    void testCheckIn_StatusInvalid() {
        registration.setStatus(ActivityRegistrationStatus.CHECKED_IN);

        when(registrationMapper.selectById(1L)).thenReturn(registration);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                registrationService.checkIn(1L)
        );

        assertEquals(ResultCode.BOOKING_STATUS_INVALID.getCode(), exception.getCode());
    }
}
