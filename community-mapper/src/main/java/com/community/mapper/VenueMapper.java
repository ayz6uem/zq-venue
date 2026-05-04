package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.Venue;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface VenueMapper extends BaseMapper<Venue> {

    @Select("SELECT v.* FROM venue v WHERE v.deleted = 0 AND v.status = 'AVAILABLE' " +
            "AND v.capacity >= #{minCapacity} ORDER BY v.hourly_fee ASC")
    List<Venue> findAvailableVenuesWithCapacity(@Param("minCapacity") Integer minCapacity);

    @Select("SELECT v.* FROM venue v WHERE v.deleted = 0 AND v.type = #{type} ORDER BY v.created_at DESC")
    List<Venue> findByType(@Param("type") String type);
}
