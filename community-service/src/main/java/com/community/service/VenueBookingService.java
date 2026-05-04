package com.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.dto.venue.VenueBookingCreateDTO;
import com.community.entity.VenueBooking;
import com.community.vo.venue.VenueBookingVO;

import java.util.List;

public interface VenueBookingService {

    VenueBooking createBooking(VenueBookingCreateDTO dto, Long bookerId);

    VenueBooking cancelBooking(Long bookingId, Long userId);

    VenueBooking confirmBooking(Long bookingId);

    VenueBooking getById(Long bookingId);

    VenueBookingVO getBookingDetail(Long bookingId, Long userId);

    Page<VenueBookingVO> getMyBookings(Long userId, Integer pageNum, Integer pageSize, String status);

    Page<VenueBookingVO> getBookingsByVenue(Long venueId, Integer pageNum, Integer pageSize, String status);

    void checkBookingConflict(Long venueId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, Long excludeBookingId);
}
