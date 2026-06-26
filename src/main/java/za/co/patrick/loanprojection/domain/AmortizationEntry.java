package za.co.patrick.loanprojection.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AmortizationEntry(
        int installmentNumber,
        LocalDate paymentDate,
        BigDecimal appliedAnnualInterestRate,
        BigDecimal openingBalance,
        BigDecimal scheduledPaymentAmount,
        BigDecimal extraPaymentAmount,
        BigDecimal totalPaymentAmount,
        BigDecimal principalPortion,
        BigDecimal interestPortion,
        BigDecimal closingBalance
) {
}
