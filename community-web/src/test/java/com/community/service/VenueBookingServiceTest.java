package com.community.service;

import com.community.common.enums.VenueBookingStatus;
import com.community.common.enums.VenueStatus;
import com.community.common.enums.VenueType;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.dto.venue.VenueBookingCreateDTO;
import com.community.entity.Venue;
import com.community.entity.VenueBooking;
import com.community.mapper.VenueBookingMapper;
import com.community.mapper.VenueMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
class VenueBookingServiceTest {

    @Mock
    private VenueBookingMapper venueBookingMapper;

    @Mock
    private VenueMapper venueMapper;

    @Mock
    private VenueService venueService;

    @Mock
    private WebSocketNotificationService notificationService;

    @InjectMocks
    private VenueBookingServiceImpl venueBookingService;

    private Venue venue;
    private VenueBooking booking;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();

        venue = Venue.builder()
                .id(1L)
                .name("测试场地")
                .type(VenueType.HALL)
                .location("测试位置")
                .capacity(100)
                .hourlyFee(new BigDecimal("100.00"))
                .status(VenueStatus.AVAILABLE)
                .openTime(LocalTime.of(8, 0))
                .closeTime(LocalTime.of(22, 0))
                .build();

        booking = VenueBooking.builder()
                .id(1L)
                .venueId(1L)
                .bookerId(1L)
                .startTime(now.plusDays(1).withHour(10).withMinute(0))
                .endTime(now.plusDays(1).withHour(12).withMinute(0))
                .attendeeCount(10)
                .status(VenueBookingStatus.PENDING)
                .fee(new BigDecimal("200.00"))
                .build();
    }

    @Test
    @DisplayName("测试场地时间冲突检测 - 无冲突")
    void testCheckBookingConflict_NoConflict() {
        when(venueBookingMapper.findConflictingBookings(anyLong(), any(), any()))
                .thenReturn(Collections.emptyList());

        assertDoesNotThrow(() ->
                venueBookingService.checkBookingConflict(1L, now.plusDays(1), now.plusDays(2), null)
        );
    }

    @Test
    @DisplayName("测试场地时间冲突检测 - 有冲突")
    void testCheckBookingConflict_WithConflict() {
        VenueBooking conflictingBooking = VenueBooking.builder()
                .id(2L)
                .venueId(1L)
                .startTime(now.plusDays(1).withHour(11, 0))
                .endTime(now.plusDays(1).withHour(13, 0))
                .status(VenueBookingStatus.CONFIRMED)
                .build();

        when(venueBookingMapper.findConflictingBookings(anyLong(), any(), any()))
                .thenReturn(List.of(conflictingBooking));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                venueBookingService.checkBookingConflict(1L,
                        now.plusDays(1).withHour(10, 0),
                        now.plusDays(1).withHour(12, 0),
                        null)
        );

        assertEquals(ResultCode.VENUE_BOOKING_CONFLICT.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试场地时间冲突检测 - 排除自身")
    void testCheckBookingConflict_ExcludeSelf() {
        VenueBooking conflictingBooking = VenueBooking.builder()
                .id(1L)
                .venueId(1L)
                .startTime(now.plusDays(1).withHour(11, 0))
                .endTime(now.plusDays(1).withHour(13, 0))
                .status(VenueBookingStatus.CONFIRMED)
                .build();

        when(venueBookingMapper.findConflictingBookings(anyLong(), any(), any()))
                .thenReturn(List.of(conflictingBooking));

        assertDoesNotThrow(() ->
                venueBookingService.checkBookingConflict(1L,
                        now.plusDays(1).withHour(10, 0),
                        now.plusDays(1).withHour(12, 0),
                        1L)
        );
    }

    @Test
    @DisplayName("测试取消预约 - 提前24小时以上可取消")
    void testCancelBooking_Before24Hours() {
        booking.setStartTime(now.plusHours(25));
        booking.setStatus(VenueBookingStatus.CONFIRMED);

        when(venueBookingMapper.selectById(1L)).thenReturn(booking);
        when(venueBookingMapper.updateById(any())).thenReturn(1);

        VenueBooking result = venueBookingService.cancelBooking(1L, 1L);

        assertEquals(VenueBookingStatus.CANCELLED, result.getStatus());
    }

    @Test
    @DisplayName("测试取消预约 - 24小时内不可取消")
    void testCancelBooking_Within24Hours() {
        booking.setStartTime(now.plusHours(23));
        booking.setStatus(VenueBookingStatus.CONFIRMED);

        when(venueBookingMapper.selectById(1L)).thenReturn(booking);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                venueBookingService.cancelBooking(1L, 1L)
        );

        assertEquals(ResultCode.VENUE_BOOKING_CANCEL_TIME_EXCEEDED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试取消预约 - 状态不可取消")
    void testCancelBooking_StatusNotCancelable() {
        booking.setStatus(VenueBookingStatus.CANCELLED);

        when(venueBookingMapper.selectById(1L)).thenReturn(booking);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                venueBookingService.cancelBooking(1L, 1L)
        );

        assertEquals(ResultCode.BOOKING_STATUS_INVALID.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试取消预约 - 非预约人不可取消")
    void testCancelBooking_NotBooker() {
        booking.setStatus(VenueBookingStatus.PENDING);

        when(venueBookingMapper.selectById(1L)).thenReturn(booking);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                venueBookingService.cancelBooking(1L, 2L)
        );

        assertEquals(ResultCode.FORBIDDEN.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试确认预约 - PENDING状态可确认")
    void testConfirmBooking_PendingStatus() {
        booking.setStatus(VenueBookingStatus.PENDING);

        when(venueBookingMapper.selectById(1L)).thenReturn(booking);
        when(venueBookingMapper.updateById(any())).thenReturn(1);

        VenueBooking result = venueBookingService.confirmBooking(1L);

        assertEquals(VenueBookingStatus.CONFIRMED, result.getStatus());
    }

    @Test
    @DisplayName("测试确认预约 - 非PENDING状态不可确认")
    void testConfirmBooking_NotPendingStatus() {
        booking.setStatus(VenueBookingStatus.CONFIRMED);

        when(venueBookingMapper.selectById(1L)).thenReturn(booking);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                venueBookingService.confirmBooking(1L)
        );

        assertEquals(ResultCode.BOOKING_STATUS_INVALID.getCode(), exception.getCode());
    }
}
