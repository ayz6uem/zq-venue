package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.constant.CommonConstants;
import com.community.common.enums.VenueBookingStatus;
import com.community.common.enums.VenueStatus;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.common.util.CommonUtils;
import com.community.dto.venue.VenueBookingCreateDTO;
import com.community.entity.Venue;
import com.community.entity.VenueBooking;
import com.community.mapper.VenueBookingMapper;
import com.community.mapper.VenueMapper;
import com.community.vo.venue.VenueBookingVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VenueBookingServiceImpl implements VenueBookingService {

    private final VenueBookingMapper venueBookingMapper;
    private final VenueMapper venueMapper;
    private final VenueService venueService;
    private final WebSocketNotificationService notificationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "venueAvailability", allEntries = true)
    public VenueBooking createBooking(VenueBookingCreateDTO dto, Long bookerId) {
        Venue venue = venueService.getById(dto.getVenueId());

        validateBookingTime(venue, dto.getStartTime(), dto.getEndTime());

        checkBookingConflict(dto.getVenueId(), dto.getStartTime(), dto.getEndTime(), null);

        if (dto.getAttendeeCount() > venue.getCapacity()) {
            throw new BusinessException(ResultCode.VENUE_CAPACITY_EXCEEDED);
        }

        long hours = calculateHours(dto.getStartTime(), dto.getEndTime());
        BigDecimal fee = venue.getHourlyFee().multiply(BigDecimal.valueOf(hours));

        VenueBooking booking = VenueBooking.builder()
                .venueId(dto.getVenueId())
                .bookerId(bookerId)
                .purpose(dto.getPurpose())
                .startTime(dto.getStartTime())
                .endTime(dto.getEndTime())
                .attendeeCount(dto.getAttendeeCount())
                .status(VenueBookingStatus.PENDING)
                .fee(fee)
                .build();

        venueBookingMapper.insert(booking);
        log.info("创建场地预约成功: bookingId={}, venueId={}, bookerId={}",
                booking.getId(), dto.getVenueId(), bookerId);

        notificationService.notifyBookingCreated(booking);

        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "venueAvailability", allEntries = true)
    public VenueBooking cancelBooking(Long bookingId, Long userId) {
        VenueBooking booking = getById(bookingId);

        if (!booking.getBookerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        if (!booking.getStatus().canCancel()) {
            throw new BusinessException(ResultCode.BOOKING_STATUS_INVALID);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = booking.getStartTime();
        long hoursBeforeStart = Duration.between(now, startTime).toHours();

        if (hoursBeforeStart < CommonConstants.CANCEL_BEFORE_HOURS) {
            throw new BusinessException(ResultCode.VENUE_BOOKING_CANCEL_TIME_EXCEEDED);
        }

        booking.setStatus(VenueBookingStatus.CANCELLED);
        venueBookingMapper.updateById(booking);
        log.info("取消场地预约成功: bookingId={}", bookingId);

        notificationService.notifyBookingCancelled(booking);

        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public VenueBooking confirmBooking(Long bookingId) {
        VenueBooking booking = getById(bookingId);

        if (!booking.getStatus().canConfirm()) {
            throw new BusinessException(ResultCode.BOOKING_STATUS_INVALID, "当前状态不可确认");
        }

        booking.setStatus(VenueBookingStatus.CONFIRMED);
        venueBookingMapper.updateById(booking);
        log.info("确认场地预约成功: bookingId={}", bookingId);

        notificationService.notifyBookingConfirmed(booking);

        return booking;
    }

    @Override
    public VenueBooking getById(Long bookingId) {
        VenueBooking booking = venueBookingMapper.selectById(bookingId);
        if (booking == null) {
            throw new BusinessException(ResultCode.BOOKING_NOT_FOUND);
        }
        return booking;
    }

    @Override
    public VenueBookingVO getBookingDetail(Long bookingId, Long userId) {
        VenueBooking booking = getById(bookingId);

        if (!booking.getBookerId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        return toBookingVO(booking);
    }

    @Override
    public Page<VenueBookingVO> getMyBookings(Long userId, Integer pageNum, Integer pageSize, String status) {
        if (pageNum == null || pageNum < 1) {
            pageNum = CommonConstants.DEFAULT_PAGE_NUM;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = CommonConstants.DEFAULT_PAGE_SIZE;
        }

        Page<VenueBooking> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VenueBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VenueBooking::getBookerId, userId);

        if (StringUtils.hasText(status)) {
            wrapper.eq(VenueBooking::getStatusCode, status);
        }
        wrapper.orderByDesc(VenueBooking::getCreatedAt);

        Page<VenueBooking> bookingPage = venueBookingMapper.selectPage(page, wrapper);

        List<VenueBookingVO> voList = new ArrayList<>();
        for (VenueBooking booking : bookingPage.getRecords()) {
            voList.add(toBookingVO(booking));
        }

        Page<VenueBookingVO> voPage = new Page<>(pageNum, pageSize, bookingPage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public Page<VenueBookingVO> getBookingsByVenue(Long venueId, Integer pageNum, Integer pageSize, String status) {
        if (pageNum == null || pageNum < 1) {
            pageNum = CommonConstants.DEFAULT_PAGE_NUM;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = CommonConstants.DEFAULT_PAGE_SIZE;
        }

        Page<VenueBooking> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<VenueBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VenueBooking::getVenueId, venueId);

        if (StringUtils.hasText(status)) {
            wrapper.eq(VenueBooking::getStatusCode, status);
        }
        wrapper.orderByDesc(VenueBooking::getCreatedAt);

        Page<VenueBooking> bookingPage = venueBookingMapper.selectPage(page, wrapper);

        List<VenueBookingVO> voList = new ArrayList<>();
        for (VenueBooking booking : bookingPage.getRecords()) {
            voList.add(toBookingVO(booking));
        }

        Page<VenueBookingVO> voPage = new Page<>(pageNum, pageSize, bookingPage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public void checkBookingConflict(Long venueId, LocalDateTime startTime, LocalDateTime endTime, Long excludeBookingId) {
        List<VenueBooking> conflictingBookings = venueBookingMapper.findConflictingBookings(venueId, startTime, endTime);

        for (VenueBooking booking : conflictingBookings) {
            if (excludeBookingId != null && booking.getId().equals(excludeBookingId)) {
                continue;
            }

            if (CommonUtils.isTimeOverlap(startTime, endTime, booking.getStartTime(), booking.getEndTime())) {
                log.warn("场地预约时间冲突: venueId={}, requested: {} ~ {}, existing: {} ~ {}",
                        venueId, startTime, endTime, booking.getStartTime(), booking.getEndTime());
                throw new BusinessException(ResultCode.VENUE_BOOKING_CONFLICT);
            }
        }
    }

    private void validateBookingTime(Venue venue, LocalDateTime startTime, LocalDateTime endTime) {
        if (!VenueStatus.AVAILABLE.equals(venue.getStatus())) {
            throw new BusinessException(ResultCode.VENUE_NOT_AVAILABLE);
        }

        if (startTime.isAfter(endTime)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "开始时间必须早于结束时间");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "预约时间必须是未来时间");
        }

        LocalTime openTime = venue.getOpenTime() != null ? venue.getOpenTime() : CommonConstants.DEFAULT_OPEN_TIME;
        LocalTime closeTime = venue.getCloseTime() != null ? venue.getCloseTime() : CommonConstants.DEFAULT_CLOSE_TIME;

        LocalTime bookingStartTime = startTime.toLocalTime();
        LocalTime bookingEndTime = endTime.toLocalTime();

        if (bookingStartTime.isBefore(openTime) || bookingEndTime.isAfter(closeTime)) {
            throw new BusinessException(ResultCode.VENUE_BOOKING_TIME_INVALID,
                    String.format("预约时间必须在开放时间内 (%s - %s)", openTime, closeTime));
        }

        if (!startTime.toLocalDate().equals(endTime.toLocalDate())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "预约时间必须在同一天内");
        }
    }

    private long calculateHours(LocalDateTime start, LocalDateTime end) {
        Duration duration = Duration.between(start, end);
        long hours = duration.toHours();
        if (duration.toMinutesPart() > 0) {
            hours += 1;
        }
        return Math.max(1, hours);
    }

    private VenueBookingVO toBookingVO(VenueBooking booking) {
        Venue venue = venueMapper.selectById(booking.getVenueId());
        String venueName = venue != null ? venue.getName() : "未知场地";

        boolean canCancel = booking.getStatus().canCancel() &&
                LocalDateTime.now().plusHours(CommonConstants.CANCEL_BEFORE_HOURS).isBefore(booking.getStartTime());

        return VenueBookingVO.builder()
                .id(booking.getId())
                .venueId(booking.getVenueId())
                .venueName(venueName)
                .bookerId(booking.getBookerId())
                .purpose(booking.getPurpose())
                .startTime(booking.getStartTime())
                .endTime(booking.getEndTime())
                .attendeeCount(booking.getAttendeeCount())
                .status(booking.getStatus())
                .fee(booking.getFee())
                .paidAt(booking.getPaidAt())
                .createdAt(booking.getCreatedAt())
                .canCancel(canCancel)
                .build();
    }
}
