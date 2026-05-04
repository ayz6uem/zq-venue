package com.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.constant.CommonConstants;
import com.community.common.enums.TargetScope;
import com.community.common.exception.BusinessException;
import com.community.common.result.ResultCode;
import com.community.dto.announcement.AnnouncementCreateDTO;
import com.community.entity.Announcement;
import com.community.mapper.AnnouncementMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final WebSocketNotificationService notificationService;

    @Transactional(rollbackFor = Exception.class)
    public Announcement createAnnouncement(AnnouncementCreateDTO dto) {
        Announcement announcement = Announcement.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .targetScope(dto.getTargetScope())
                .targetId(dto.getTargetId())
                .expiresAt(dto.getExpiresAt())
                .publishedAt(LocalDateTime.now())
                .build();

        announcementMapper.insert(announcement);
        log.info("创建公告成功: id={}, title={}", announcement.getId(), announcement.getTitle());

        notificationService.notifyNewAnnouncement(announcement);

        return announcement;
    }

    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "announcement", key = "#id")
    public Announcement updateAnnouncement(Long id, AnnouncementCreateDTO dto) {
        Announcement announcement = getById(id);

        if (StringUtils.hasText(dto.getTitle())) {
            announcement.setTitle(dto.getTitle());
        }
        if (dto.getContent() != null) {
            announcement.setContent(dto.getContent());
        }
        if (dto.getTargetScope() != null) {
            announcement.setTargetScope(dto.getTargetScope());
        }
        if (dto.getTargetId() != null) {
            announcement.setTargetId(dto.getTargetId());
        }
        if (dto.getExpiresAt() != null) {
            announcement.setExpiresAt(dto.getExpiresAt());
        }

        announcementMapper.updateById(announcement);
        log.info("更新公告成功: id={}", id);

        return announcement;
    }

    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "announcement", key = "#id")
    public void deleteAnnouncement(Long id) {
        Announcement announcement = getById(id);
        announcementMapper.deleteById(id);
        log.info("删除公告成功: id={}", id);
    }

    public Announcement getById(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "公告不存在");
        }
        return announcement;
    }

    @Cacheable(value = "announcement", key = "'list:' + #pageNum + ':' + #pageSize")
    public Page<Announcement> getAnnouncementList(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = CommonConstants.DEFAULT_PAGE_NUM;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = CommonConstants.DEFAULT_PAGE_SIZE;
        }

        Page<Announcement> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Announcement::getPublishedAt);

        return announcementMapper.selectPage(page, wrapper);
    }

    public List<Announcement> getActiveAnnouncements(Integer limit) {
        if (limit == null || limit < 1) {
            limit = 10;
        }
        return announcementMapper.findActiveAnnouncements(limit);
    }

    public List<Announcement> getRelevantAnnouncements(Long venueId, Long activityId) {
        return announcementMapper.findRelevantForUser(venueId, activityId);
    }
}
