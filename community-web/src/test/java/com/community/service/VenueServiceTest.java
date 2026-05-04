package com.community.service;

import com.community.common.enums.VenueStatus;
import com.community.common.enums.VenueType;
import com.community.dto.venue.VenueCreateDTO;
import com.community.dto.venue.VenueUpdateDTO;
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
class VenueServiceTest {

    @Mock
    private VenueMapper venueMapper;

    @Mock
    private VenueBookingMapper venueBookingMapper;

    @InjectMocks
    private VenueServiceImpl venueService;

    private Venue venue;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        today = LocalDate.now();

        venue = Venue.builder()
                .id(1L)
                .name("测试场地")
                .type(VenueType.HALL)
                .location("测试位置")
                .capacity(100)
                .facilities("[\"投影仪\",\"音响\"]")
                .images("[\"image1.jpg\"]")
                .hourlyFee(new BigDecimal("100.00"))
                .status(VenueStatus.AVAILABLE)
                .openTime(LocalTime.of(8, 0))
                .closeTime(LocalTime.of(22, 0))
                .build();
    }

    @Test
    @DisplayName("测试创建场地 - 成功")
    void testCreateVenue_Success() {
        VenueCreateDTO dto = VenueCreateDTO.builder()
                .name("新场地")
                .type(VenueType.MEETING_ROOM)
                .capacity(50)
                .hourlyFee(new BigDecimal("50.00"))
                .facilities(List.of("投影仪", "白板"))
                .build();

        when(venueMapper.insert(any())).thenReturn(1);

        Venue result = venueService.createVenue(dto);

        assertNotNull(result);
        assertEquals("新场地", result.getName());
        assertEquals(VenueStatus.AVAILABLE, result.getStatus());
    }

    @Test
    @DisplayName("测试获取场地 - 成功")
    void testGetById_Success() {
        when(venueMapper.selectById(1L)).thenReturn(venue);

        Venue result = venueService.getById(1L);

        assertNotNull(result);
        assertEquals("测试场地", result.getName());
    }

    @Test
    @DisplayName("测试获取场地 - 不存在")
    void testGetById_NotFound() {
        when(venueMapper.selectById(1L)).thenReturn(null);

        assertThrows(Exception.class, () -> venueService.getById(1L));
    }

    @Test
    @DisplayName("测试获取可用场地 - 成功")
    void testGetAvailableVenues_Success() {
        List<Venue> venues = List.of(venue);
        when(venueMapper.findAvailableVenuesWithCapacity(anyInt())).thenReturn(venues);

        List<Venue> result = venueService.getAvailableVenues(10);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("测试场地可用性查询 - 可用状态")
    void testGetVenueAvailability_Available() {
        when(venueMapper.selectById(1L)).thenReturn(venue);
        when(venueBookingMapper.findByVenueAndDate(anyLong(), any())).thenReturn(Collections.emptyList());

        var result = venueService.getVenueAvailability(1L, today);

        assertNotNull(result);
        assertTrue(result.getTimeSlots().size() > 0);
    }

    @Test
    @DisplayName("测试场地可用性查询 - 维护中")
    void testGetVenueAvailability_UnderMaintenance() {
        venue.setStatus(VenueStatus.MAINTENANCE);
        when(venueMapper.selectById(1L)).thenReturn(venue);
        when(venueBookingMapper.findByVenueAndDate(anyLong(), any())).thenReturn(Collections.emptyList());

        var result = venueService.getVenueAvailability(1L, today);

        assertNotNull(result);
        assertTrue(result.getTimeSlots().stream()
                .allMatch(slot -> slot.getStatus() == com.community.dto.venue.VenueAvailabilityDTO.TimeSlotStatus.UNAVAILABLE));
    }

    @Test
    @DisplayName("测试场地可用性查询 - 有预约")
    void testGetVenueAvailability_WithBooking() {
        VenueBooking booking = VenueBooking.builder()
                .id(1L)
                .venueId(1L)
                .startTime(today.atTime(10, 0))
                .endTime(today.atTime(12, 0))
                .build();

        when(venueMapper.selectById(1L)).thenReturn(venue);
        when(venueBookingMapper.findByVenueAndDate(anyLong(), any())).thenReturn(List.of(booking));

        var result = venueService.getVenueAvailability(1L, today);

        assertNotNull(result);
        assertTrue(result.getTimeSlots().stream()
                .anyMatch(slot -> slot.getStatus() == com.community.dto.venue.VenueAvailabilityDTO.TimeSlotStatus.BOOKED));
    }

    @Test
    @DisplayName("测试更新场地 - 成功")
    void testUpdateVenue_Success() {
        VenueUpdateDTO dto = VenueUpdateDTO.builder()
                .name("更新后的场地")
                .status(VenueStatus.MAINTENANCE)
                .build();

        when(venueMapper.selectById(1L)).thenReturn(venue);
        when(venueMapper.updateById(any())).thenReturn(1);

        Venue result = venueService.updateVenue(1L, dto);

        assertNotNull(result);
        assertEquals("更新后的场地", result.getName());
        assertEquals(VenueStatus.MAINTENANCE, result.getStatus());
    }

    @Test
    @DisplayName("测试场地类型转换")
    void testVenueTypeConversion() {
        venue.setType(VenueType.GARDEN);

        assertEquals(VenueType.GARDEN.getCode(), venue.getTypeCode());

        venue.setTypeCode("SPORTS_COURT");
        assertEquals(VenueType.SPORTS_COURT, venue.getType());
    }

    @Test
    @DisplayName("测试场地状态转换")
    void testVenueStatusConversion() {
        venue.setStatus(VenueStatus.MAINTENANCE);

        assertEquals(VenueStatus.MAINTENANCE.getCode(), venue.getStatusCode());

        venue.setStatusCode("CLOSED");
        assertEquals(VenueStatus.CLOSED, venue.getStatus());
    }
}
