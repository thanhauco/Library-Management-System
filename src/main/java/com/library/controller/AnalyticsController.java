package com.library.controller;

import com.library.dto.AnalyticsDTO;
import com.library.service.AnalyticsService;
import io.swagger.annotations.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * REST Controller for analytics.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-07-20
 */
@RestController
@RequestMapping("/api/v1/analytics")
@Api(tags = "Analytics")
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    @ApiOperation(value = "Get analytics for a date range")
    public ResponseEntity<AnalyticsDTO> getAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(analyticsService.getAnalytics(startDate, endDate));
    }

    @GetMapping("/monthly/{year}/{month}")
    @ApiOperation(value = "Get monthly analytics")
    public ResponseEntity<AnalyticsDTO> getMonthly(
            @PathVariable int year,
            @PathVariable int month) {
        return ResponseEntity.ok(analyticsService.getMonthlyAnalytics(year, month));
    }

    @GetMapping("/yearly/{year}")
    @ApiOperation(value = "Get yearly analytics")
    public ResponseEntity<AnalyticsDTO> getYearly(@PathVariable int year) {
        return ResponseEntity.ok(analyticsService.getYearlyAnalytics(year));
    }

    @GetMapping("/realtime")
    @ApiOperation(value = "Get real-time metrics")
    public ResponseEntity<AnalyticsDTO> getRealTime() {
        return ResponseEntity.ok(analyticsService.getRealTimeMetrics());
    }
}
