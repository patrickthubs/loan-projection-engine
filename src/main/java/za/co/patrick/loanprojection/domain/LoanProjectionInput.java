package za.co.patrick.loanprojection.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record LoanProjectionInput(
        BigDecimal principal,
        BigDecimal annualInterestRate,
        int termMonths,
        RepaymentFrequency repaymentFrequency,
        LocalDate startDate,
        BigDecimal originationFee,
        BigDecimal monthlyServiceFee,
        List<ExtraPayment> extraPayments,
        List<RecurringExtraPayment> recurringExtraPayments,
        List<InterestRateAdjustment> interestRateAdjustments
) {
}
