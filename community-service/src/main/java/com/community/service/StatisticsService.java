package com.community.service;

import com.community.common.enums.ActivityCategory;
import com.community.common.enums.ActivityStatus;
import com.community.common.enums.VenueBookingStatus;
import com.community.entity.CommunityActivity;
import com.community.entity.Venue;
import com.community.entity.VenueBooking;
import com.community.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final VenueMapper venueMapper;
    private final VenueBookingMapper venueBookingMapper;
    private final ActivityMapper activityMapper;
    private final ActivityRegistrationMapper registrationMapper;
    private final ActivityFeedbackMapper feedbackMapper;
    private final CommunityMemberMapper memberMapper;
    private final VenueService venueService;

    @Cacheable(value = "statistics", key = "'overview'")
    public Map<String, Object> getOverviewStatistics() {
        Map<String, Object> result = new LinkedHashMap<>();

        Long totalVenues = venueMapper.selectCount(null);
        Long totalBookings = venueBookingMapper.selectCount(null);
        Long totalActivities = activityMapper.selectCount(null);
        Long totalRegistrations = registrationMapper.selectCount(null);
        Long verifiedMembers = memberMapper.countVerifiedMembers();

        result.put("totalVenues", totalVenues);
        result.put("totalBookings", totalBookings);
        result.put("totalActivities", totalActivities);
        result.put("totalRegistrations", totalRegistrations);
        result.put("verifiedMembers", verifiedMembers);

        return result;
    }

    @Cacheable(value = "statistics", key = "'venue-usage:' + #startDate + ':' + #endDate")
    public List<Map<String, Object>> getVenueUsageStatistics(LocalDate startDate, LocalDate endDate) {
        List<Venue> venues = venueMapper.selectList(null);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Venue venue : venues) {
            double usageRate = venueService.calculateVenueUsageRate(venue.getId(), startDate, endDate);
            Long completedBookings = venueBookingMapper.countCompletedByVenueId(venue.getId());

            Map<String, Object> venueStats = new LinkedHashMap<>();
            venueStats.put("venueId", venue.getId());
            venueStats.put("venueName", venue.getName());
            venueStats.put("venueType", venue.getTypeCode());
            venueStats.put("usageRate", String.format("%.2f", usageRate));
            venueStats.put("completedBookings", completedBookings);

            result.add(venueStats);
        }

        result.sort((a, b) -> Double.compare(
                Double.parseDouble((String) b.get("usageRate")),
                Double.parseDouble((String) a.get("usageRate"))
        ));

        return result;
    }

    @Cacheable(value = "statistics", key = "'activity-participation:' + #startDate + ':' + #endDate")
    public Map<String, Object> getActivityParticipationStatistics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> result = new LinkedHashMap<>();

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        List<CommunityActivity> activities = activityMapper.findByDateRange(start, end);

        int totalActivities = activities.size();
        int completedActivities = 0;
        int cancelledActivities = 0;
        int totalParticipants = 0;

        for (CommunityActivity activity : activities) {
            if (ActivityStatus.COMPLETED.equals(activity.getStatus())) {
                completedActivities++;
            } else if (ActivityStatus.CANCELLED.equals(activity.getStatus())) {
                cancelledActivities++;
            }

            if (activity.getCurrentParticipants() != null) {
                totalParticipants += activity.getCurrentParticipants();
            }
        }

        double participationRate = totalActivities > 0 ?
                (double) totalParticipants / (totalActivities * 100) * 100 : 0;

        result.put("totalActivities", totalActivities);
        result.put("completedActivities", completedActivities);
        result.put("cancelledActivities", cancelledActivities);
        result.put("totalParticipants", totalParticipants);
        result.put("participationRate", String.format("%.2f", participationRate));

        return result;
    }

    @Cacheable(value = "statistics", key = "'activity-category'")
    public List<Map<String, Object>> getActivityCategoryStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();

        for (ActivityCategory category : ActivityCategory.values()) {
            List<CommunityActivity> activities = activityMapper.findByCategory(category.getCode());

            int total = activities.size();
            int completed = 0;
            int totalParticipants = 0;

            for (CommunityActivity activity : activities) {
                if (ActivityStatus.COMPLETED.equals(activity.getStatus())) {
                    completed++;
                }
                if (activity.getCurrentParticipants() != null) {
                    totalParticipants += activity.getCurrentParticipants();
                }
            }

            Map<String, Object> categoryStats = new LinkedHashMap<>();
            categoryStats.put("categoryCode", category.getCode());
            categoryStats.put("categoryName", category.getDesc());
            categoryStats.put("totalActivities", total);
            categoryStats.put("completedActivities", completed);
            categoryStats.put("totalParticipants", totalParticipants);

            result.add(categoryStats);
        }

        return result;
    }

    @Cacheable(value = "statistics", key = "'satisfaction-trend:' + #months")
    public List<Map<String, Object>> getSatisfactionTrend(Integer months) {
        if (months == null || months < 1) {
            months = 6;
        }

        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (int i = months - 1; i >= 0; i--) {
            LocalDate monthStart = now.minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);

            LocalDateTime start = monthStart.atStartOfDay();
            LocalDateTime end = monthEnd.atTime(LocalTime.MAX);

            List<CommunityActivity> activities = activityMapper.findByDateRange(start, end);

            double totalRating = 0;
            int feedbackCount = 0;

            for (CommunityActivity activity : activities) {
                Double avgRating = feedbackMapper.calculateAverageRating(activity.getId());
                if (avgRating != null) {
                    totalRating += avgRating;
                    feedbackCount++;
                }
            }

            double avgSatisfaction = feedbackCount > 0 ? totalRating / feedbackCount : 0;

            Map<String, Object> monthStats = new LinkedHashMap<>();
            monthStats.put("month", monthStart.getMonthValue() + "月");
            monthStats.put("year", monthStart.getYear());
            monthStats.put("activities", activities.size());
            monthStats.put("feedbackCount", feedbackCount);
            monthStats.put("averageSatisfaction", String.format("%.2f", avgSatisfaction));

            result.add(monthStats);
        }

        return result;
    }
}
