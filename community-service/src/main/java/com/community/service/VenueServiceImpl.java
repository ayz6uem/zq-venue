package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.constant.CommonConstants;
import com.community.common.enums.VenueStatus;
import com.community.common.enums.VenueType;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.common.util.CommonUtils;
import com.community.dto.venue.VenueAvailabilityDTO;
import com.community.dto.venue.VenueCreateDTO;
import com.community.dto.venue.VenueUpdateDTO;
import com.community.entity.Venue;
import com.community.entity.VenueBooking;
import com.community.mapper.VenueBookingMapper;
import com.community.mapper.VenueMapper;
import com.community.vo.venue.VenueVO;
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

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VenueServiceImpl implements VenueService {

    private final VenueMapper venueMapper;
    private final VenueBookingMapper venueBookingMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Venue createVenue(VenueCreateDTO dto) {
        Venue venue = Venue.builder()
                .name(dto.getName())
                .type(dto.getType())
                .location(dto.getLocation())
                .capacity(dto.getCapacity())
                .hourlyFee(dto.getHourlyFee())
                .status(VenueStatus.AVAILABLE)
                .openTime(dto.getOpenTime() != null ? dto.getOpenTime() : CommonConstants.DEFAULT_OPEN_TIME)
                .closeTime(dto.getCloseTime() != null ? dto.getCloseTime() : CommonConstants.DEFAULT_CLOSE_TIME)
                .contactName(dto.getContactName())
                .contactPhone(dto.getContactPhone())
                .build();

        if (!CollectionUtils.isEmpty(dto.getFacilities())) {
            venue.setFacilities(CommonUtils.toJson(dto.getFacilities()));
        }
        if (!CollectionUtils.isEmpty(dto.getImages())) {
            venue.setImages(CommonUtils.toJson(dto.getImages()));
        }

        venueMapper.insert(venue);
        log.info("创建场地成功: id={}, name={}", venue.getId(), venue.getName());
        return venue;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "venue", key = "#id")
    public Venue updateVenue(Long id, VenueUpdateDTO dto) {
        Venue venue = getById(id);

        if (StringUtils.hasText(dto.getName())) {
            venue.setName(dto.getName());
        }
        if (dto.getType() != null) {
            venue.setType(dto.getType());
        }
        if (StringUtils.hasText(dto.getLocation())) {
            venue.setLocation(dto.getLocation());
        }
        if (dto.getCapacity() != null) {
            venue.setCapacity(dto.getCapacity());
        }
        if (dto.getHourlyFee() != null) {
            venue.setHourlyFee(dto.getHourlyFee());
        }
        if (dto.getStatus() != null) {
            venue.setStatus(dto.getStatus());
        }
        if (dto.getOpenTime() != null) {
            venue.setOpenTime(dto.getOpenTime());
        }
        if (dto.getCloseTime() != null) {
            venue.setCloseTime(dto.getCloseTime());
        }
        if (StringUtils.hasText(dto.getContactName())) {
            venue.setContactName(dto.getContactName());
        }
        if (StringUtils.hasText(dto.getContactPhone())) {
            venue.setContactPhone(dto.getContactPhone());
        }
        if (!CollectionUtils.isEmpty(dto.getFacilities())) {
            venue.setFacilities(CommonUtils.toJson(dto.getFacilities()));
        }
        if (!CollectionUtils.isEmpty(dto.getImages())) {
            venue.setImages(CommonUtils.toJson(dto.getImages()));
        }

        venueMapper.updateById(venue);
        log.info("更新场地成功: id={}", id);
        return venue;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "venue", key = "#id")
    public void deleteVenue(Long id) {
        Venue venue = getById(id);
        venueMapper.deleteById(id);
        log.info("删除场地成功: id={}", id);
    }

    @Override
    public Venue getById(Long id) {
        Venue venue = venueMapper.selectById(id);
        if (venue == null) {
            throw new BusinessException(ResultCode.VENUE_NOT_FOUND);
        }
        return venue;
    }

    @Override
    @Cacheable(value = "venue", key = "#id")
    public VenueVO getVenueDetail(Long id) {
        Venue venue = getById(id);
        return toVenueVO(venue);
    }

    @Override
    public Page<VenueVO> getVenueList(Integer pageNum, Integer pageSize, String type, String status) {
        if (pageNum == null || pageNum < 1) {
            pageNum = CommonConstants.DEFAULT_PAGE_NUM;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = CommonConstants.DEFAULT_PAGE_SIZE;
        }
        if (pageSize > CommonConstants.MAX_PAGE_SIZE) {
            pageSize = CommonConstants.MAX_PAGE_SIZE;
        }

        Page<Venue> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Venue> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(type)) {
            wrapper.eq(Venue::getTypeCode, type);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Venue::getStatusCode, status);
        }
        wrapper.orderByDesc(Venue::getCreatedAt);

        Page<Venue> venuePage = venueMapper.selectPage(page, wrapper);

        List<VenueVO> voList = new ArrayList<>();
        for (Venue venue : venuePage.getRecords()) {
            voList.add(toVenueVO(venue));
        }

        Page<VenueVO> voPage = new Page<>(pageNum, pageSize, venuePage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public List<Venue> getAvailableVenues(Integer minCapacity) {
        if (minCapacity == null) {
            minCapacity = 1;
        }
        return venueMapper.findAvailableVenuesWithCapacity(minCapacity);
    }

    @Override
    @Cacheable(value = "venueAvailability", key = "#venueId + ':' + #date")
    public VenueAvailabilityDTO getVenueAvailability(Long venueId, LocalDate date) {
        Venue venue = getById(venueId);

        List<VenueAvailabilityDTO.TimeSlotDTO> timeSlots = new ArrayList<>();

        LocalTime openTime = venue.getOpenTime() != null ? venue.getOpenTime() : CommonConstants.DEFAULT_OPEN_TIME;
        LocalTime closeTime = venue.getCloseTime() != null ? venue.getCloseTime() : CommonConstants.DEFAULT_CLOSE_TIME;

        LocalDateTime dayStart = date.atTime(openTime);
        LocalDateTime dayEnd = date.atTime(closeTime);

        List<VenueBooking> bookings = venueBookingMapper.findByVenueAndDate(
                venueId, dayStart);

        for (LocalTime time = openTime; time.isBefore(closeTime); time = time.plusHours(1)) {
            LocalDateTime slotStart = date.atTime(time);
            LocalDateTime slotEnd = date.atTime(time.plusHours(1));

            VenueAvailabilityDTO.TimeSlotStatus status = VenueAvailabilityDTO.TimeSlotStatus.AVAILABLE;
            Long bookingId = null;

            if (!venue.getStatus().equals(VenueStatus.AVAILABLE)) {
                status = VenueAvailabilityDTO.TimeSlotStatus.UNAVAILABLE;
            } else {
                for (VenueBooking booking : bookings) {
                    if (CommonUtils.isTimeOverlap(slotStart, slotEnd, booking.getStartTime(), booking.getEndTime())) {
                        status = VenueAvailabilityDTO.TimeSlotStatus.BOOKED;
                        bookingId = booking.getId();
                        break;
                    }
                }
            }

            timeSlots.add(VenueAvailabilityDTO.TimeSlotDTO.builder()
                    .startTime(time.toString())
                    .endTime(time.plusHours(1).toString())
                    .status(status)
                    .bookingId(bookingId)
                    .build());
        }

        return VenueAvailabilityDTO.builder()
                .venueId(venueId)
                .date(date)
                .timeSlots(timeSlots)
                .build();
    }

    @Override
    public double calculateVenueUsageRate(Long venueId, LocalDate startDate, LocalDate endDate) {
        Venue venue = getById(venueId);

        LocalTime openTime = venue.getOpenTime() != null ? venue.getOpenTime() : CommonConstants.DEFAULT_OPEN_TIME;
        LocalTime closeTime = venue.getCloseTime() != null ? venue.getCloseTime() : CommonConstants.DEFAULT_CLOSE_TIME;

        long dailyHours = Duration.between(openTime, closeTime).toHours();
        long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        long totalHours = dailyHours * totalDays;

        if (totalHours <= 0) {
            return 0.0;
        }

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        LambdaQueryWrapper<VenueBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VenueBooking::getVenueId, venueId)
                .in(VenueBooking::getStatusCode, "CONFIRMED", "COMPLETED")
                .ge(VenueBooking::getStartTime, start)
                .lt(VenueBooking::getEndTime, end);

        List<VenueBooking> bookings = venueBookingMapper.selectList(wrapper);

        long bookedHours = 0;
        for (VenueBooking booking : bookings) {
            LocalDateTime bookingStart = booking.getStartTime().isBefore(start) ? start : booking.getStartTime();
            LocalDateTime bookingEnd = booking.getEndTime().isAfter(end) ? end : booking.getEndTime();

            if (bookingStart.isBefore(bookingEnd)) {
                bookedHours += Duration.between(bookingStart, bookingEnd).toHours();
            }
        }

        return (double) bookedHours / totalHours * 100;
    }

    private VenueVO toVenueVO(Venue venue) {
        List<String> facilities = parseJsonArray(venue.getFacilities());
        List<String> images = parseJsonArray(venue.getImages());

        return VenueVO.builder()
                .id(venue.getId())
                .name(venue.getName())
                .type(venue.getType())
                .location(venue.getLocation())
                .capacity(venue.getCapacity())
                .facilities(facilities)
                .images(images)
                .hourlyFee(venue.getHourlyFee())
                .status(venue.getStatus())
                .openTime(venue.getOpenTime())
                .closeTime(venue.getCloseTime())
                .contactName(venue.getContactName())
                .contactPhone(venue.getContactPhone())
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
