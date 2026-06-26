package za.co.patrick.loanprojection.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import za.co.patrick.loanprojection.domain.RateAdjustmentStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InterestRateAdjustmentRequest(
        @NotNull
        LocalDate effectiveDate,
        @NotNull
        @DecimalMin(value = "0.0")
        BigDecimal annualInterestRate,
        @NotNull
        RateAdjustmentStrategy strategy,
        @DecimalMin(value = "0.0")
        BigDecimal paymentChangeCapPercent
) {
}
