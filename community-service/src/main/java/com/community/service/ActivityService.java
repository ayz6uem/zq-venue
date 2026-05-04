package com.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.dto.activity.ActivityCreateDTO;
import com.community.dto.activity.ActivityUpdateDTO;
import com.community.entity.CommunityActivity;
import com.community.vo.activity.ActivityVO;

import java.util.List;

public interface ActivityService {

    CommunityActivity createActivity(ActivityCreateDTO dto, Long organizerId);

    CommunityActivity updateActivity(Long id, ActivityUpdateDTO dto);

    void cancelActivity(Long id);

    CommunityActivity getById(Long id);

    ActivityVO getActivityDetail(Long id, Long userId);

    Page<ActivityVO> getActivityList(Integer pageNum, Integer pageSize, String category, String status);

    List<ActivityVO> getUpcomingActivities(Integer limit);

    List<ActivityVO> getMyActivities(Long organizerId);

    void updateActivityStatus(CommunityActivity activity);
}
