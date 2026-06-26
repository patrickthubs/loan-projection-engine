package za.co.patrick.loanprojection.api;

import za.co.patrick.loanprojection.domain.RepaymentFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record LoanProjectionSummaryResponse(
        UUID projectionId,
        BigDecimal principal,
        BigDecimal annualInterestRate,
        int termMonths,
        RepaymentFrequency repaymentFrequency,
        LocalDate startDate,
        BigDecimal originationFee,
        BigDecimal monthlyServiceFee,
        BigDecimal periodicInstallment,
        BigDecimal totalRepayment,
        BigDecimal totalInterest,
        BigDecimal totalFees,
        BigDecimal totalExtraPayments,
        LocalDate projectedPayoffDate,
        int scheduleLength
) {
}
