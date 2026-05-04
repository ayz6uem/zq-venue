package com.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.community.common.result.Result;
import com.community.dto.announcement.AnnouncementCreateDTO;
import com.community.entity.Announcement;
import com.community.service.AnnouncementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public Result<Page<Announcement>> getAnnouncementList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize) {
        Page<Announcement> result = announcementService.getAnnouncementList(pageNum, pageSize);
        return Result.success(result);
    }

    @GetMapping("/active")
    public Result<List<Announcement>> getActiveAnnouncements(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<Announcement> announcements = announcementService.getActiveAnnouncements(limit);
        return Result.success(announcements);
    }

    @GetMapping("/{id}")
    public Result<Announcement> getAnnouncement(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        return Result.success(announcement);
    }

    @PostMapping
    public Result<Announcement> createAnnouncement(@Valid @RequestBody AnnouncementCreateDTO dto) {
        Announcement announcement = announcementService.createAnnouncement(dto);
        return Result.success(announcement);
    }

    @PutMapping("/{id}")
    public Result<Announcement> updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestBody AnnouncementCreateDTO dto) {
        Announcement announcement = announcementService.updateAnnouncement(id, dto);
        return Result.success(announcement);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return Result.success();
    }
}
