package com.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.dto.venue.VenueAvailabilityDTO;
import com.community.dto.venue.VenueCreateDTO;
import com.community.dto.venue.VenueUpdateDTO;
import com.community.entity.Venue;
import com.community.vo.venue.VenueVO;

import java.time.LocalDate;
import java.util.List;

public interface VenueService {

    Venue createVenue(VenueCreateDTO dto);

    Venue updateVenue(Long id, VenueUpdateDTO dto);

    void deleteVenue(Long id);

    Venue getById(Long id);

    VenueVO getVenueDetail(Long id);

    Page<VenueVO> getVenueList(Integer pageNum, Integer pageSize, String type, String status);

    List<Venue> getAvailableVenues(Integer minCapacity);

    VenueAvailabilityDTO getVenueAvailability(Long venueId, LocalDate date);

    double calculateVenueUsageRate(Long venueId, LocalDate startDate, LocalDate endDate);
}
