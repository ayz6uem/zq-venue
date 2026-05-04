package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.CommunityActivity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ActivityMapper extends BaseMapper<CommunityActivity> {

    @Select("SELECT ca.* FROM community_activity ca WHERE ca.deleted = 0 " +
            "AND ca.status IN ('PUBLISHED', 'REGISTRATION_OPEN') " +
            "AND ca.start_time > NOW() " +
            "ORDER BY ca.start_time ASC LIMIT #{limit}")
    List<CommunityActivity> findUpcomingActivities(@Param("limit") Integer limit);

    @Select("SELECT ca.* FROM community_activity ca WHERE ca.deleted = 0 " +
            "AND ca.organizer_id = #{organizerId} ORDER BY ca.created_at DESC")
    List<CommunityActivity> findByOrganizerId(@Param("organizerId") Long organizerId);

    @Select("SELECT ca.* FROM community_activity ca WHERE ca.deleted = 0 " +
            "AND ca.category = #{category} ORDER BY ca.created_at DESC")
    List<CommunityActivity> findByCategory(@Param("category") String category);

    @Update("UPDATE community_activity SET current_participants = current_participants + #{increment} " +
            "WHERE id = #{activityId} AND deleted = 0")
    int incrementParticipants(@Param("activityId") Long activityId, @Param("increment") Integer increment);

    @Update("UPDATE community_activity SET current_participants = current_participants - #{decrement} " +
            "WHERE id = #{activityId} AND deleted = 0")
    int decrementParticipants(@Param("activityId") Long activityId, @Param("decrement") Integer decrement);

    @Select("SELECT ca.* FROM community_activity ca WHERE ca.deleted = 0 " +
            "AND ca.status != 'CANCELLED' " +
            "AND ca.start_time >= #{startDate} AND ca.start_time < #{endDate} " +
            "ORDER BY ca.start_time ASC")
    List<CommunityActivity> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
