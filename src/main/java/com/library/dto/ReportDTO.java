package com.library.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for generated reports.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@ApiModel(description = "Report data")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportDTO {

    @ApiModelProperty(value = "Report ID")
    private String reportId;

    @ApiModelProperty(value = "Report name")
    private String name;

    @ApiModelProperty(value = "Report type")
    private ReportType type;

    @ApiModelProperty(value = "Report period start date")
    private LocalDate periodStart;

    @ApiModelProperty(value = "Report period end date")
    private LocalDate periodEnd;

    @ApiModelProperty(value = "Report generation timestamp")
    private LocalDateTime generatedAt;

    @ApiModelProperty(value = "User who generated the report")
    private String generatedBy;

    @ApiModelProperty(value = "Report data/content")
    private Map<String, Object> data;

    @ApiModelProperty(value = "Summary statistics")
    private Map<String, Object> summary;

    public enum ReportType {
        LOAN_REPORT("Loan Report"),
        FINE_REPORT("Fine Report"),
        USER_ACTIVITY_REPORT("User Activity Report"),
        INVENTORY_REPORT("Inventory Report"),
        OVERDUE_REPORT("Overdue Report"),
        POPULAR_BOOKS_REPORT("Popular Books Report"),
        CATEGORY_REPORT("Category Report"),
        FINANCIAL_REPORT("Financial Report");

        private final String displayName;

        ReportType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
