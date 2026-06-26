package za.co.patrick.loanprojection.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InterestRateAdjustment(
        LocalDate effectiveDate,
        BigDecimal annualInterestRate,
        RateAdjustmentStrategy strategy,
        BigDecimal paymentChangeCapPercent
) {
}
