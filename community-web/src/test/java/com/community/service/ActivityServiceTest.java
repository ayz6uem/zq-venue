package com.community.service;

import com.community.common.enums.ActivityStatus;
import com.community.common.enums.OrganizerType;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.dto.activity.ActivityCreateDTO;
import com.community.dto.activity.ActivityUpdateDTO;
import com.community.entity.CommunityActivity;
import com.community.entity.Venue;
import com.community.mapper.ActivityRegistrationMapper;
import com.community.mapper.ActivityMapper;
import com.community.mapper.VenueMapper;
import com.community.vo.activity.ActivityVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
class ActivityServiceTest {

    @Mock
    private ActivityMapper activityMapper;

    @Mock
    private ActivityRegistrationMapper registrationMapper;

    @Mock
    private VenueMapper venueMapper;

    @Mock
    private ActivityRegistrationService registrationService;

    @Mock
    private WebSocketNotificationService notificationService;

    @InjectMocks
    private ActivityServiceImpl activityService;

    private CommunityActivity activity;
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
                .organizerId(1L)
                .organizerType(OrganizerType.COMMUNITY)
                .build();
    }

    @Test
    @DisplayName("测试创建活动 - 成功")
    void testCreateActivity_Success() {
        ActivityCreateDTO dto = ActivityCreateDTO.builder()
                .title("新活动")
                .venueId(1L)
                .startTime(now.plusDays(1))
                .endTime(now.plusDays(1).plusHours(2))
                .maxParticipants(50)
                .build();

        Venue venue = Venue.builder().id(1L).name("测试场地").build();
        when(venueMapper.selectById(1L)).thenReturn(venue);
        when(activityMapper.insert(any())).thenReturn(1);

        CommunityActivity result = activityService.createActivity(dto, 1L);

        assertNotNull(result);
        assertEquals(ActivityStatus.DRAFT, result.getStatus());
    }

    @Test
    @DisplayName("测试创建活动 - 开始时间晚于结束时间")
    void testCreateActivity_StartTimeAfterEndTime() {
        ActivityCreateDTO dto = ActivityCreateDTO.builder()
                .title("新活动")
                .startTime(now.plusDays(2))
                .endTime(now.plusDays(1))
                .maxParticipants(50)
                .build();

        BusinessException exception = assertThrows(BusinessException.class, () ->
                activityService.createActivity(dto, 1L)
        );

        assertEquals(ResultCode.BAD_REQUEST.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试取消活动 - DRAFT状态可取消")
    void testCancelActivity_DraftStatus() {
        activity.setStatus(ActivityStatus.DRAFT);

        when(activityMapper.selectById(1L)).thenReturn(activity);
        when(activityMapper.updateById(any())).thenReturn(1);
        doNothing().when(registrationService).cancelAllRegistrationsForActivity(1L);

        assertDoesNotThrow(() -> activityService.cancelActivity(1L));

        verify(activityMapper, times(1)).updateById(any());
        assertEquals(ActivityStatus.CANCELLED, activity.getStatus());
    }

    @Test
    @DisplayName("测试取消活动 - COMPLETED状态不可取消")
    void testCancelActivity_CompletedStatus() {
        activity.setStatus(ActivityStatus.COMPLETED);

        when(activityMapper.selectById(1L)).thenReturn(activity);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                activityService.cancelActivity(1L)
        );

        assertEquals(ResultCode.BOOKING_STATUS_INVALID.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试获取活动详情 - 成功")
    void testGetActivityDetail_Success() {
        when(activityMapper.selectById(1L)).thenReturn(activity);
        when(registrationMapper.findByActivityIdAndUserId(1L, 1L))
                .thenReturn(java.util.Optional.empty());

        ActivityVO result = activityService.getActivityDetail(1L, 1L);

        assertNotNull(result);
        assertEquals(activity.getTitle(), result.getTitle());
        assertTrue(result.getCanRegister());
        assertFalse(result.getHasRegistered());
    }

    @Test
    @DisplayName("测试获取即将开始的活动")
    void testGetUpcomingActivities_Success() {
        List<CommunityActivity> activities = List.of(activity);
        when(activityMapper.findUpcomingActivities(anyInt())).thenReturn(activities);

        List<ActivityVO> result = activityService.getUpcomingActivities(10);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("测试活动状态流转 - DRAFT -> REGISTRATION_OPEN")
    void testUpdateActivityStatus_DraftToRegistrationOpen() {
        activity.setStatus(ActivityStatus.PUBLISHED);
        activity.setStartTime(now.plusHours(23));

        when(activityMapper.updateById(any())).thenReturn(1);

        activityService.updateActivityStatus(activity);

        assertEquals(ActivityStatus.REGISTRATION_OPEN, activity.getStatus());
    }

    @Test
    @DisplayName("测试活动状态流转 - REGISTRATION_OPEN -> ONGOING")
    void testUpdateActivityStatus_RegistrationOpenToOngoing() {
        activity.setStatus(ActivityStatus.REGISTRATION_OPEN);
        activity.setStartTime(now.minusHours(1));
        activity.setEndTime(now.plusHours(1));

        when(activityMapper.updateById(any())).thenReturn(1);

        activityService.updateActivityStatus(activity);

        assertEquals(ActivityStatus.ONGOING, activity.getStatus());
    }

    @Test
    @DisplayName("测试活动状态流转 - ONGOING -> COMPLETED")
    void testUpdateActivityStatus_OngoingToCompleted() {
        activity.setStatus(ActivityStatus.ONGOING);
        activity.setEndTime(now.minusHours(1));

        when(activityMapper.updateById(any())).thenReturn(1);

        activityService.updateActivityStatus(activity);

        assertEquals(ActivityStatus.COMPLETED, activity.getStatus());
    }

    @Test
    @DisplayName("测试活动状态流转 - 最终状态不改变")
    void testUpdateActivityStatus_FinalStatusNoChange() {
        activity.setStatus(ActivityStatus.COMPLETED);
        ActivityStatus originalStatus = activity.getStatus();

        activityService.updateActivityStatus(activity);

        assertEquals(originalStatus, activity.getStatus());
    }
}
