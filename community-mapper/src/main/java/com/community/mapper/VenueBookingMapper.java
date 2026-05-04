package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.VenueBooking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface VenueBookingMapper extends BaseMapper<VenueBooking> {

    @Select("SELECT vb.* FROM venue_booking vb WHERE vb.deleted = 0 " +
            "AND vb.venue_id = #{venueId} " +
            "AND vb.status IN ('PENDING', 'CONFIRMED') " +
            "AND vb.start_time < #{endTime} AND vb.end_time > #{startTime} " +
            "ORDER BY vb.start_time ASC")
    List<VenueBooking> findConflictingBookings(
            @Param("venueId") Long venueId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Select("SELECT vb.* FROM venue_booking vb WHERE vb.deleted = 0 " +
            "AND vb.booker_id = #{bookerId} ORDER BY vb.created_at DESC")
    List<VenueBooking> findByBookerId(@Param("bookerId") Long bookerId);

    @Select("SELECT vb.* FROM venue_booking vb WHERE vb.deleted = 0 " +
            "AND vb.venue_id = #{venueId} " +
            "AND vb.status IN ('PENDING', 'CONFIRMED') " +
            "AND DATE(vb.start_time) = DATE(#{date}) " +
            "ORDER BY vb.start_time ASC")
    List<VenueBooking> findByVenueAndDate(
            @Param("venueId") Long venueId,
            @Param("date") LocalDateTime date);

    @Select("SELECT COUNT(*) FROM venue_booking vb WHERE vb.deleted = 0 " +
            "AND vb.venue_id = #{venueId} " +
            "AND vb.status = 'COMPLETED'")
    Long countCompletedByVenueId(@Param("venueId") Long venueId);
}
