package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.ActivityRegistration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ActivityRegistrationMapper extends BaseMapper<ActivityRegistration> {

    @Select("SELECT ar.* FROM activity_registration ar WHERE ar.deleted = 0 " +
            "AND ar.activity_id = #{activityId} AND ar.user_id = #{userId}")
    Optional<ActivityRegistration> findByActivityIdAndUserId(
            @Param("activityId") Long activityId,
            @Param("userId") Long userId);

    @Select("SELECT ar.* FROM activity_registration ar WHERE ar.deleted = 0 " +
            "AND ar.activity_id = #{activityId} ORDER BY ar.registered_at ASC")
    List<ActivityRegistration> findByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT ar.* FROM activity_registration ar WHERE ar.deleted = 0 " +
            "AND ar.user_id = #{userId} ORDER BY ar.registered_at DESC")
    List<ActivityRegistration> findByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM activity_registration ar WHERE ar.deleted = 0 " +
            "AND ar.activity_id = #{activityId} AND ar.status != 'CANCELLED'")
    Long countByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT SUM(ar.participants) FROM activity_registration ar WHERE ar.deleted = 0 " +
            "AND ar.activity_id = #{activityId} AND ar.status != 'CANCELLED'")
    Integer sumParticipantsByActivityId(@Param("activityId") Long activityId);
}
