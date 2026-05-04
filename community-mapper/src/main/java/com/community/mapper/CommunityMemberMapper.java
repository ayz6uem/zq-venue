package com.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.entity.CommunityMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CommunityMemberMapper extends BaseMapper<CommunityMember> {

    @Select("SELECT cm.* FROM community_member cm WHERE cm.deleted = 0 " +
            "AND cm.user_id = #{userId}")
    Optional<CommunityMember> findByUserId(@Param("userId") Long userId);

    @Select("SELECT cm.* FROM community_member cm WHERE cm.deleted = 0 " +
            "AND cm.building_id = #{buildingId} ORDER BY cm.unit_no, cm.name ASC")
    List<CommunityMember> findByBuildingId(@Param("buildingId") Long buildingId);

    @Select("SELECT cm.* FROM community_member cm WHERE cm.deleted = 0 " +
            "AND cm.role = #{role} ORDER BY cm.created_at DESC")
    List<CommunityMember> findByRole(@Param("role") String role);

    @Select("SELECT COUNT(*) FROM community_member cm WHERE cm.deleted = 0 " +
            "AND cm.verified = true")
    Long countVerifiedMembers();

    @Select("SELECT COUNT(*) FROM community_member cm WHERE cm.deleted = 0 " +
            "AND cm.role = 'ADMIN'")
    Long countAdmins();
}
