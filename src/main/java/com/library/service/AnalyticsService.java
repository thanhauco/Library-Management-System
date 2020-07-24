package com.library.service;

import com.library.dto.AnalyticsDTO;
import java.time.LocalDate;

/**
 * Service for generating analytics and reports.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-07-20
 */
public interface AnalyticsService {

    /**
     * Gets analytics for a date range.
     */
    AnalyticsDTO getAnalytics(LocalDate startDate, LocalDate endDate);

    /**
     * Gets monthly analytics.
     */
    AnalyticsDTO getMonthlyAnalytics(int year, int month);

    /**
     * Gets yearly analytics.
     */
    AnalyticsDTO getYearlyAnalytics(int year);

    /**
     * Gets real-time dashboard metrics.
     */
    AnalyticsDTO getRealTimeMetrics();
}
