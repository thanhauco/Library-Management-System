package com.library.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for analytics data.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-07-20
 */
public class AnalyticsDTO {

    private LocalDateTime generatedAt;
    private String period;
    private Map<String, Long> loansByCategory;
    private Map<String, Long> loansByMonth;
    private Map<String, Long> userRegistrationsByMonth;
    private Map<String, Double> fineCollectionByMonth;
    private Long totalLoans;
    private Long totalReturns;
    private Long totalFines;
    private Double averageLoanDuration;
    private Double returnRate;

    // Getters and Setters
    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public Map<String, Long> getLoansByCategory() {
        return loansByCategory;
    }

    public void setLoansByCategory(Map<String, Long> loansByCategory) {
        this.loansByCategory = loansByCategory;
    }

    public Map<String, Long> getLoansByMonth() {
        return loansByMonth;
    }

    public void setLoansByMonth(Map<String, Long> loansByMonth) {
        this.loansByMonth = loansByMonth;
    }

    public Map<String, Long> getUserRegistrationsByMonth() {
        return userRegistrationsByMonth;
    }

    public void setUserRegistrationsByMonth(Map<String, Long> userRegistrationsByMonth) {
        this.userRegistrationsByMonth = userRegistrationsByMonth;
    }

    public Map<String, Double> getFineCollectionByMonth() {
        return fineCollectionByMonth;
    }

    public void setFineCollectionByMonth(Map<String, Double> fineCollectionByMonth) {
        this.fineCollectionByMonth = fineCollectionByMonth;
    }

    public Long getTotalLoans() {
        return totalLoans;
    }

    public void setTotalLoans(Long totalLoans) {
        this.totalLoans = totalLoans;
    }

    public Long getTotalReturns() {
        return totalReturns;
    }

    public void setTotalReturns(Long totalReturns) {
        this.totalReturns = totalReturns;
    }

    public Long getTotalFines() {
        return totalFines;
    }

    public void setTotalFines(Long totalFines) {
        this.totalFines = totalFines;
    }

    public Double getAverageLoanDuration() {
        return averageLoanDuration;
    }

    public void setAverageLoanDuration(Double averageLoanDuration) {
        this.averageLoanDuration = averageLoanDuration;
    }

    public Double getReturnRate() {
        return returnRate;
    }

    public void setReturnRate(Double returnRate) {
        this.returnRate = returnRate;
    }
}
