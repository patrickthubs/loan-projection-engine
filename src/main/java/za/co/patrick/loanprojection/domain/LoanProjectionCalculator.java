package za.co.patrick.loanprojection.domain;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class LoanProjectionCalculator {

    private static final MathContext CALCULATION_CONTEXT = new MathContext(16, RoundingMode.HALF_UP);
    private static final int MONEY_SCALE = 2;
    private static final int RATE_SCALE = 4;
    private static final int MAX_EXTRA_EXTENSION_PERIODS = 600;
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal FINAL_SETTLEMENT_THRESHOLD = new BigDecimal("0.50");
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP);

    public LoanProjectionResult calculate(LoanProjectionInput input) {
        validate(input);

        BigDecimal balance = scale(input.principal());
        int totalPeriods = input.repaymentFrequency().periodsForTermMonths(input.termMonths());
        List<InterestRateAdjustment> sortedRateAdjustments = input.interestRateAdjustments().stream()
                .sorted(Comparator.comparing(InterestRateAdjustment::effectiveDate))
                .toList();
        Map<LocalDate, BigDecimal> extraPaymentsByDate = aggregateExtraPayments(input);
        List<AmortizationEntry> schedule = new ArrayList<>();
        BigDecimal totalInterest = ZERO;
        BigDecimal totalRepayment = scale(input.originationFee());
        BigDecimal totalExtraPayments = ZERO;
        LocalDate paymentDate = input.repaymentFrequency().nextPaymentDate(input.startDate());
        BigDecimal activeAnnualRate = input.annualInterestRate();
        BigDecimal periodicRate = periodicRate(activeAnnualRate, input.repaymentFrequency());
        BigDecimal baseInstallment = baseInstallment(balance, periodicRate, totalPeriods);
        BigDecimal scheduledInstallment = scale(baseInstallment.add(input.monthlyServiceFee()));
        int maxPeriods = totalPeriods + MAX_EXTRA_EXTENSION_PERIODS;

        for (int installmentNumber = 1; installmentNumber <= maxPeriods && balance.compareTo(BigDecimal.ZERO) > 0; installmentNumber++) {
            InterestRateAdjustment applicableAdjustment = activeAdjustmentForDate(sortedRateAdjustments, paymentDate);
            BigDecimal installmentAnnualRate = applicableAdjustment == null
                    ? input.annualInterestRate()
                    : applicableAdjustment.annualInterestRate();
            RateAdjustmentStrategy strategy = applicableAdjustment == null
                    ? RateAdjustmentStrategy.RECALCULATE_PAYMENT
                    : applicableAdjustment.strategy();
            if (installmentNumber == 1 || installmentAnnualRate.compareTo(activeAnnualRate) != 0) {
                BigDecimal previousBaseInstallment = baseInstallment;
                activeAnnualRate = installmentAnnualRate;
                periodicRate = periodicRate(activeAnnualRate, input.repaymentFrequency());
                int remainingPeriods = Math.max(1, totalPeriods - installmentNumber + 1);
                if (strategy == RateAdjustmentStrategy.RECALCULATE_PAYMENT) {
                    baseInstallment = baseInstallment(balance, periodicRate, remainingPeriods);
                } else if (strategy == RateAdjustmentStrategy.RECALCULATE_PAYMENT_WITH_CAP) {
                    BigDecimal recalculatedInstallment = baseInstallment(balance, periodicRate, remainingPeriods);
                    baseInstallment = cappedInstallment(previousBaseInstallment, recalculatedInstallment, applicableAdjustment);
                } else {
                    baseInstallment = previousBaseInstallment;
                }
                if (installmentNumber == 1) {
                    scheduledInstallment = scale(baseInstallment.add(input.monthlyServiceFee()));
                }
            }

            BigDecimal openingBalance = balance;
            BigDecimal interestPortion = scale(openingBalance.multiply(periodicRate, CALCULATION_CONTEXT));
            if (baseInstallment.compareTo(interestPortion) <= 0) {
                throw new IllegalArgumentException("Rate adjustment strategy would cause non-amortizing payments.");
            }
            BigDecimal principalPortion = baseInstallment.subtract(interestPortion);
            if (principalPortion.compareTo(openingBalance) > 0) {
                principalPortion = openingBalance;
            }

            BigDecimal amortizingPayment = scale(principalPortion.add(interestPortion));
            BigDecimal extraPaymentAmount = scale(extraPaymentsByDate.getOrDefault(paymentDate, ZERO));
            BigDecimal closingBalance = scale(openingBalance.subtract(principalPortion).subtract(extraPaymentAmount));
            if (installmentNumber >= totalPeriods && closingBalance.compareTo(FINAL_SETTLEMENT_THRESHOLD) <= 0) {
                principalPortion = scale(principalPortion.add(closingBalance));
                amortizingPayment = scale(principalPortion.add(interestPortion));
                closingBalance = ZERO;
            }
            if (closingBalance.compareTo(BigDecimal.ZERO) > 0 && installmentNumber == maxPeriods) {
                principalPortion = scale(principalPortion.add(closingBalance));
                amortizingPayment = scale(principalPortion.add(interestPortion));
                closingBalance = ZERO;
            }
            if (closingBalance.compareTo(BigDecimal.ZERO) < 0) {
                BigDecimal overpayment = closingBalance.abs();
                extraPaymentAmount = scale(extraPaymentAmount.subtract(overpayment));
                closingBalance = ZERO;
            }

            BigDecimal scheduledPaymentAmount = scale(amortizingPayment.add(input.monthlyServiceFee()));
            BigDecimal totalPaymentAmount = scale(scheduledPaymentAmount.add(extraPaymentAmount));

            schedule.add(new AmortizationEntry(
                    installmentNumber,
                    paymentDate,
                    scaleRate(activeAnnualRate),
                    scale(openingBalance),
                    scheduledPaymentAmount,
                    extraPaymentAmount,
                    totalPaymentAmount,
                    scale(principalPortion),
                    interestPortion,
                    closingBalance
            ));

            totalInterest = scale(totalInterest.add(interestPortion));
            totalRepayment = scale(totalRepayment.add(totalPaymentAmount));
            totalExtraPayments = scale(totalExtraPayments.add(extraPaymentAmount));
            balance = closingBalance;
            paymentDate = input.repaymentFrequency().nextPaymentDate(paymentDate);
        }

        LocalDate payoffDate = schedule.isEmpty() ? input.startDate() : schedule.getLast().paymentDate();
        BigDecimal totalFees = scale(input.originationFee().add(input.monthlyServiceFee().multiply(BigDecimal.valueOf(schedule.size()))));
        return new LoanProjectionResult(
                scheduledInstallment,
                totalRepayment,
                totalInterest,
                totalFees,
                totalExtraPayments,
                payoffDate,
                List.copyOf(schedule)
        );
    }

    private void validate(LoanProjectionInput input) {
        if (input.principal() == null || input.principal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Principal must be greater than zero.");
        }
        if (input.termMonths() <= 0) {
            throw new IllegalArgumentException("Term months must be greater than zero.");
        }
        if (input.annualInterestRate() == null || input.annualInterestRate().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Annual interest rate must be zero or greater.");
        }
        if (input.repaymentFrequency() == null) {
            throw new IllegalArgumentException("Repayment frequency is required.");
        }
        if (input.startDate() == null) {
            throw new IllegalArgumentException("Start date is required.");
        }
        if (input.originationFee() == null || input.originationFee().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Origination fee must be zero or greater.");
        }
        if (input.monthlyServiceFee() == null || input.monthlyServiceFee().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Monthly service fee must be zero or greater.");
        }
        for (ExtraPayment extraPayment : input.extraPayments()) {
            if (extraPayment.paymentDate() == null || extraPayment.paymentDate().isBefore(input.startDate().plusDays(1))) {
                throw new IllegalArgumentException("Extra payments must be scheduled after the loan start date.");
            }
            if (extraPayment.amount() == null || extraPayment.amount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Extra payments must be greater than zero.");
            }
        }
        for (RecurringExtraPayment recurringExtraPayment : input.recurringExtraPayments()) {
            if (recurringExtraPayment.startDate() == null || recurringExtraPayment.startDate().isBefore(input.startDate().plusDays(1))) {
                throw new IllegalArgumentException("Recurring extra payments must start after the loan start date.");
            }
            if (recurringExtraPayment.amount() == null || recurringExtraPayment.amount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Recurring extra payments must be greater than zero.");
            }
            if (recurringExtraPayment.recurrenceFrequency() == null) {
                throw new IllegalArgumentException("Recurring extra payments require a recurrence frequency.");
            }
            if (recurringExtraPayment.endDate() != null && recurringExtraPayment.endDate().isBefore(recurringExtraPayment.startDate())) {
                throw new IllegalArgumentException("Recurring extra payment end date must not be before the start date.");
            }
        }
        for (InterestRateAdjustment interestRateAdjustment : input.interestRateAdjustments()) {
            if (interestRateAdjustment.effectiveDate() == null || interestRateAdjustment.effectiveDate().isBefore(input.startDate().plusDays(1))) {
                throw new IllegalArgumentException("Interest rate adjustments must be effective after the loan start date.");
            }
            if (interestRateAdjustment.annualInterestRate() == null || interestRateAdjustment.annualInterestRate().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Adjusted annual interest rates must be zero or greater.");
            }
            if (interestRateAdjustment.strategy() == null) {
                throw new IllegalArgumentException("Interest rate adjustments require a strategy.");
            }
            if (interestRateAdjustment.strategy() == RateAdjustmentStrategy.RECALCULATE_PAYMENT_WITH_CAP) {
                if (interestRateAdjustment.paymentChangeCapPercent() == null || interestRateAdjustment.paymentChangeCapPercent().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("Capped payment adjustments require a positive payment change cap percent.");
                }
            }
            if (interestRateAdjustment.paymentChangeCapPercent() != null && interestRateAdjustment.paymentChangeCapPercent().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Payment change cap percent must be zero or greater.");
            }
        }
    }

    private BigDecimal baseInstallment(BigDecimal principal, BigDecimal periodicRate, int totalPeriods) {
        if (periodicRate.compareTo(BigDecimal.ZERO) == 0) {
            return scale(principal.divide(BigDecimal.valueOf(totalPeriods), MONEY_SCALE, RoundingMode.HALF_UP));
        }

        BigDecimal denominator = BigDecimal.ONE.subtract(
                BigDecimal.ONE.divide(
                        BigDecimal.ONE.add(periodicRate).pow(totalPeriods, CALCULATION_CONTEXT),
                        CALCULATION_CONTEXT
                ),
                CALCULATION_CONTEXT
        );
        return scale(principal.multiply(periodicRate, CALCULATION_CONTEXT).divide(denominator, MONEY_SCALE, RoundingMode.HALF_UP));
    }

    private Map<LocalDate, BigDecimal> aggregateExtraPayments(LoanProjectionInput input) {
        Map<LocalDate, BigDecimal> amounts = new HashMap<>();
        input.extraPayments().stream()
                .sorted(Comparator.comparing(ExtraPayment::paymentDate))
                .forEach(extraPayment -> amounts.merge(extraPayment.paymentDate(), scale(extraPayment.amount()), BigDecimal::add));
        LocalDate contractualEndDate = input.startDate().plusMonths(input.termMonths());
        input.recurringExtraPayments().forEach(recurringExtraPayment -> {
            LocalDate occurrenceDate = recurringExtraPayment.startDate();
            while (!occurrenceDate.isAfter(contractualEndDate)
                    && (recurringExtraPayment.endDate() == null || !occurrenceDate.isAfter(recurringExtraPayment.endDate()))) {
                amounts.merge(occurrenceDate, scale(recurringExtraPayment.amount()), BigDecimal::add);
                occurrenceDate = recurringExtraPayment.recurrenceFrequency().nextOccurrence(occurrenceDate);
            }
        });
        return amounts;
    }

    private BigDecimal periodicRate(BigDecimal annualInterestRate, RepaymentFrequency repaymentFrequency) {
        return annualInterestRate
                .divide(HUNDRED, 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(repaymentFrequency.periodsPerYear()), 10, RoundingMode.HALF_UP);
    }

    private InterestRateAdjustment activeAdjustmentForDate(List<InterestRateAdjustment> adjustments, LocalDate paymentDate) {
        InterestRateAdjustment activeAdjustment = null;
        for (InterestRateAdjustment adjustment : adjustments) {
            if (!adjustment.effectiveDate().isAfter(paymentDate)) {
                activeAdjustment = adjustment;
            }
        }
        return activeAdjustment;
    }

    private BigDecimal cappedInstallment(
            BigDecimal previousBaseInstallment,
            BigDecimal recalculatedInstallment,
            InterestRateAdjustment applicableAdjustment
    ) {
        BigDecimal capMultiplier = BigDecimal.ONE.add(
                applicableAdjustment.paymentChangeCapPercent().divide(HUNDRED, 8, RoundingMode.HALF_UP)
        );
        BigDecimal cappedUpperBound = previousBaseInstallment.multiply(capMultiplier, CALCULATION_CONTEXT);
        return scale(recalculatedInstallment.min(cappedUpperBound));
    }

    private BigDecimal scale(BigDecimal value) {
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal scaleRate(BigDecimal value) {
        return value.setScale(RATE_SCALE, RoundingMode.HALF_UP);
    }
}
