package com.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.result.Result;
import com.community.dto.venue.VenueBookingCreateDTO;
import com.community.entity.VenueBooking;
import com.community.service.VenueBookingService;
import com.community.vo.venue.VenueBookingVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/venue-bookings")
@RequiredArgsConstructor
public class VenueBookingController {

    private final VenueBookingService bookingService;

    @PostMapping
    public Result<VenueBooking> createBooking(
            @Valid @RequestBody VenueBookingCreateDTO dto,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        VenueBooking booking = bookingService.createBooking(dto, userId);
        return Result.success(booking);
    }

    @GetMapping("/{id}")
    public Result<VenueBookingVO> getBookingDetail(
            @PathVariable Long id,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        VenueBookingVO booking = bookingService.getBookingDetail(id, userId);
        return Result.success(booking);
    }

    @GetMapping("/mine")
    public Result<Page<VenueBookingVO>> getMyBookings(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        Page<VenueBookingVO> bookings = bookingService.getMyBookings(userId, pageNum, pageSize, status);
        return Result.success(bookings);
    }

    @PutMapping("/{id}/cancel")
    public Result<VenueBooking> cancelBooking(
            @PathVariable Long id,
            @RequestHeader(required = false, defaultValue = "1") Long userId) {
        VenueBooking booking = bookingService.cancelBooking(id, userId);
        return Result.success(booking);
    }

    @PutMapping("/{id}/confirm")
    public Result<VenueBooking> confirmBooking(@PathVariable Long id) {
        VenueBooking booking = bookingService.confirmBooking(id);
        return Result.success(booking);
    }
}
