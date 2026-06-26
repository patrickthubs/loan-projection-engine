package za.co.patrick.loanprojection.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record LoanProjectionResult(
        BigDecimal periodicInstallment,
        BigDecimal totalRepayment,
        BigDecimal totalInterest,
        BigDecimal totalFees,
        BigDecimal totalExtraPayments,
        LocalDate projectedPayoffDate,
        List<AmortizationEntry> schedule
) {
}
