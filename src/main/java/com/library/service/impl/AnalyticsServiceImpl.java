package com.library.service.impl;

import com.library.dto.AnalyticsDTO;
import com.library.repository.FineRepository;
import com.library.repository.LoanRepository;
import com.library.repository.UserRepository;
import com.library.service.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;

/**
 * Implementation of AnalyticsService.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-07-20
 */
@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsServiceImpl.class);

    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final UserRepository userRepository;

    public AnalyticsServiceImpl(LoanRepository loanRepository,
            FineRepository fineRepository,
            UserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Cacheable(value = "analytics", key = "#startDate + '-' + #endDate")
    public AnalyticsDTO getAnalytics(LocalDate startDate, LocalDate endDate) {
        logger.info("Generating analytics from {} to {}", startDate, endDate);

        AnalyticsDTO analytics = new AnalyticsDTO();
        analytics.setGeneratedAt(LocalDateTime.now());
        analytics.setPeriod(startDate + " to " + endDate);
        analytics.setLoansByCategory(new HashMap<>());
        analytics.setLoansByMonth(new HashMap<>());
        analytics.setTotalLoans(loanRepository.count());
        analytics.setTotalFines(fineRepository.count());

        return analytics;
    }

    @Override
    public AnalyticsDTO getMonthlyAnalytics(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);
        return getAnalytics(start, end);
    }

    @Override
    public AnalyticsDTO getYearlyAnalytics(int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);
        return getAnalytics(start, end);
    }

    @Override
    @Cacheable(value = "realTimeMetrics")
    public AnalyticsDTO getRealTimeMetrics() {
        logger.debug("Getting real-time metrics");

        AnalyticsDTO metrics = new AnalyticsDTO();
        metrics.setGeneratedAt(LocalDateTime.now());
        metrics.setPeriod("Real-time");
        metrics.setTotalLoans(loanRepository.count());
        metrics.setTotalFines(fineRepository.count());

        return metrics;
    }
}
