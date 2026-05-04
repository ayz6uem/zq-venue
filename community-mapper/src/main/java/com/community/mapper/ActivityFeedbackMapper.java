package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.ActivityFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ActivityFeedbackMapper extends BaseMapper<ActivityFeedback> {

    @Select("SELECT af.* FROM activity_feedback af WHERE af.deleted = 0 " +
            "AND af.activity_id = #{activityId} ORDER BY af.created_at DESC")
    List<ActivityFeedback> findByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT af.* FROM activity_feedback af WHERE af.deleted = 0 " +
            "AND af.activity_id = #{activityId} AND af.user_id = #{userId}")
    Optional<ActivityFeedback> findByActivityIdAndUserId(
            @Param("activityId") Long activityId,
            @Param("userId") Long userId);

    @Select("SELECT AVG(af.rating) FROM activity_feedback af WHERE af.deleted = 0 " +
            "AND af.activity_id = #{activityId}")
    Double calculateAverageRating(@Param("activityId") Long activityId);

    @Select("SELECT COUNT(*) FROM activity_feedback af WHERE af.deleted = 0 " +
            "AND af.activity_id = #{activityId}")
    Long countByActivityId(@Param("activityId") Long activityId);
}
