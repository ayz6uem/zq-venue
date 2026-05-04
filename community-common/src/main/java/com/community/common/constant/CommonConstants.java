package com.community.common.constant;

import java.time.LocalTime;

public final class CommonConstants {

    private CommonConstants() {
    }

    public static final String DEFAULT_TIMEZONE = "Asia/Shanghai";

    public static final LocalTime DEFAULT_OPEN_TIME = LocalTime.of(8, 0);
    public static final LocalTime DEFAULT_CLOSE_TIME = LocalTime.of(22, 0);

    public static final Integer CANCEL_BEFORE_HOURS = 24;

    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String TIME_PATTERN = "HH:mm:ss";
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    public static final Integer MAX_RATING = 5;
    public static final Integer MIN_RATING = 1;

    public static final Integer DEFAULT_PAGE_SIZE = 10;
    public static final Integer MAX_PAGE_SIZE = 100;
    public static final Integer DEFAULT_PAGE_NUM = 1;

    public static final String CACHE_PREFIX_VENUE_AVAILABILITY = "venue:availability:";
    public static final String CACHE_PREFIX_STATISTICS = "statistics:";

    public static final Integer CACHE_TTL_MINUTES = 30;
    public static final Integer CACHE_MAX_SIZE = 1000;
}
