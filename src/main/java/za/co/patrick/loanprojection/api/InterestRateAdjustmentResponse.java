package za.co.patrick.loanprojection.api;

import za.co.patrick.loanprojection.domain.RateAdjustmentStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InterestRateAdjustmentResponse(
        LocalDate effectiveDate,
        BigDecimal annualInterestRate,
        RateAdjustmentStrategy strategy,
        BigDecimal paymentChangeCapPercent
) {
}
