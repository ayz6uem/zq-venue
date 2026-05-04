package com.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.result.Result;
import com.community.dto.venue.VenueAvailabilityDTO;
import com.community.dto.venue.VenueCreateDTO;
import com.community.dto.venue.VenueUpdateDTO;
import com.community.entity.Venue;
import com.community.service.VenueService;
import com.community.vo.venue.VenueVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
public class VenueController {

    private final VenueService venueService;

    @GetMapping
    public Result<Page<VenueVO>> getVenueList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        Page<VenueVO> result = venueService.getVenueList(pageNum, pageSize, type, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<VenueVO> getVenueDetail(@PathVariable Long id) {
        VenueVO venue = venueService.getVenueDetail(id);
        return Result.success(venue);
    }

    @GetMapping("/{id}/availability")
    public Result<VenueAvailabilityDTO> getVenueAvailability(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        VenueAvailabilityDTO availability = venueService.getVenueAvailability(id, date);
        return Result.success(availability);
    }

    @GetMapping("/available")
    public Result<List<Venue>> getAvailableVenues(
            @RequestParam(required = false) Integer minCapacity) {
        List<Venue> venues = venueService.getAvailableVenues(minCapacity);
        return Result.success(venues);
    }

    @PostMapping
    public Result<Venue> createVenue(@Valid @RequestBody VenueCreateDTO dto) {
        Venue venue = venueService.createVenue(dto);
        return Result.success(venue);
    }

    @PutMapping("/{id}")
    public Result<Venue> updateVenue(
            @PathVariable Long id,
            @Valid @RequestBody VenueUpdateDTO dto) {
        Venue venue = venueService.updateVenue(id, dto);
        return Result.success(venue);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteVenue(@PathVariable Long id) {
        venueService.deleteVenue(id);
        return Result.success();
    }
}
