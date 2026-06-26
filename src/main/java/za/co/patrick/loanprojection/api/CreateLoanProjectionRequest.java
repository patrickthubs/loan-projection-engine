package za.co.patrick.loanprojection.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import za.co.patrick.loanprojection.domain.RepaymentFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateLoanProjectionRequest(
        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal principal,
        @NotNull
        @DecimalMin(value = "0.0")
        BigDecimal annualInterestRate,
        @Min(1)
        int termMonths,
        @NotNull
        RepaymentFrequency repaymentFrequency,
        @NotNull
        LocalDate startDate,
        @DecimalMin(value = "0.0")
        BigDecimal originationFee,
        @DecimalMin(value = "0.0")
        BigDecimal monthlyServiceFee,
        @Valid
        List<ExtraPaymentRequest> extraPayments,
        @Valid
        List<RecurringExtraPaymentRequest> recurringExtraPayments,
        @Valid
        List<InterestRateAdjustmentRequest> interestRateAdjustments
) {
}
