package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AnnouncementMapper extends BaseMapper<Announcement> {

    @Select("SELECT a.* FROM announcement a WHERE a.deleted = 0 " +
            "AND (a.expires_at IS NULL OR a.expires_at > NOW()) " +
            "AND a.published_at IS NOT NULL " +
            "ORDER BY a.published_at DESC LIMIT #{limit}")
    List<Announcement> findActiveAnnouncements(@Param("limit") Integer limit);

    @Select("SELECT a.* FROM announcement a WHERE a.deleted = 0 " +
            "AND a.target_scope = #{targetScope} AND a.target_id = #{targetId} " +
            "AND (a.expires_at IS NULL OR a.expires_at > NOW()) " +
            "ORDER BY a.published_at DESC")
    List<Announcement> findByTarget(
            @Param("targetScope") String targetScope,
            @Param("targetId") Long targetId);

    @Select("SELECT a.* FROM announcement a WHERE a.deleted = 0 " +
            "AND (a.target_scope = 'ALL' " +
            "OR (a.target_scope = 'SPECIFIC_VENUE' AND a.target_id = #{venueId}) " +
            "OR (a.target_scope = 'SPECIFIC_ACTIVITY' AND a.target_id = #{activityId})) " +
            "AND (a.expires_at IS NULL OR a.expires_at > NOW()) " +
            "AND a.published_at IS NOT NULL " +
            "ORDER BY a.published_at DESC")
    List<Announcement> findRelevantForUser(
            @Param("venueId") Long venueId,
            @Param("activityId") Long activityId);
}
