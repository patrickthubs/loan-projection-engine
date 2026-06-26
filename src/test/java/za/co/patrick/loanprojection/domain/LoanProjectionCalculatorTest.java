package za.co.patrick.loanprojection.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LoanProjectionCalculatorTest {

    private final LoanProjectionCalculator calculator = new LoanProjectionCalculator();

    @Test
    void shouldGenerateFullMonthlySchedule() {
        LoanProjectionInput input = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.MONTHLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of()
        );

        LoanProjectionResult result = calculator.calculate(input);

        assertThat(result.schedule()).hasSize(60);
        assertThat(result.periodicInstallment()).isEqualByComparingTo("5529.58");
        assertThat(result.totalInterest()).isEqualByComparingTo("81774.83");
        assertThat(result.totalFees()).isEqualByComparingTo("0.00");
        assertThat(result.totalExtraPayments()).isEqualByComparingTo("0.00");
        assertThat(result.projectedPayoffDate()).isEqualTo(LocalDate.of(2031, 7, 1));
        assertThat(result.schedule().getLast().closingBalance()).isEqualByComparingTo("0.00");
        assertThat(result.schedule().getFirst().appliedAnnualInterestRate()).isEqualByComparingTo("11.7500");
    }

    @Test
    void shouldPayOffSoonerWhenExtraPaymentsExist() {
        LoanProjectionInput baseline = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.MONTHLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of()
        );
        LoanProjectionInput accelerated = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.MONTHLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(new ExtraPayment(
                        new BigDecimal("5000.00"),
                        LocalDate.of(2027, 1, 1),
                        "Tax refund"
                )),
                List.of(),
                List.of()
        );

        LoanProjectionResult baselineResult = calculator.calculate(baseline);
        LoanProjectionResult acceleratedResult = calculator.calculate(accelerated);

        assertThat(acceleratedResult.schedule().size()).isLessThan(baselineResult.schedule().size());
        assertThat(acceleratedResult.totalInterest()).isLessThan(baselineResult.totalInterest());
        assertThat(acceleratedResult.projectedPayoffDate()).isBefore(baselineResult.projectedPayoffDate());
        assertThat(acceleratedResult.totalExtraPayments()).isEqualByComparingTo("5000.00");
    }

    @Test
    void shouldIncreaseInstallmentWhenRateAdjustmentRaisesAnnualRate() {
        LoanProjectionInput baseline = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.MONTHLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of()
        );
        LoanProjectionInput adjusted = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.MONTHLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of(new InterestRateAdjustment(
                        LocalDate.of(2028, 1, 1),
                        new BigDecimal("13.25"),
                        RateAdjustmentStrategy.RECALCULATE_PAYMENT,
                        null
                ))
        );

        LoanProjectionResult baselineResult = calculator.calculate(baseline);
        LoanProjectionResult adjustedResult = calculator.calculate(adjusted);

        AmortizationEntry beforeAdjustment = adjustedResult.schedule().stream()
                .filter(entry -> entry.paymentDate().equals(LocalDate.of(2027, 12, 1)))
                .findFirst()
                .orElseThrow();
        AmortizationEntry afterAdjustment = adjustedResult.schedule().stream()
                .filter(entry -> entry.paymentDate().equals(LocalDate.of(2028, 1, 1)))
                .findFirst()
                .orElseThrow();

        assertThat(afterAdjustment.appliedAnnualInterestRate()).isEqualByComparingTo("13.2500");
        assertThat(afterAdjustment.scheduledPaymentAmount()).isGreaterThan(beforeAdjustment.scheduledPaymentAmount());
        assertThat(adjustedResult.totalInterest()).isGreaterThan(baselineResult.totalInterest());
    }

    @Test
    void shouldApplyRecurringExtraPaymentsAcrossMultipleMonths() {
        LoanProjectionInput baseline = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.MONTHLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of()
        );
        LoanProjectionInput recurring = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.MONTHLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(new RecurringExtraPayment(
                        new BigDecimal("1000.00"),
                        LocalDate.of(2026, 10, 1),
                        LocalDate.of(2027, 3, 1),
                        RecurrenceFrequency.MONTHLY,
                        "Monthly top-up"
                )),
                List.of()
        );

        LoanProjectionResult baselineResult = calculator.calculate(baseline);
        LoanProjectionResult recurringResult = calculator.calculate(recurring);

        assertThat(recurringResult.totalExtraPayments()).isEqualByComparingTo("6000.00");
        assertThat(recurringResult.totalInterest()).isLessThan(baselineResult.totalInterest());
        assertThat(recurringResult.projectedPayoffDate()).isBefore(baselineResult.projectedPayoffDate());
    }

    @Test
    void shouldGenerateWeeklySchedule() {
        LoanProjectionInput input = new LoanProjectionInput(
                new BigDecimal("52000.00"),
                new BigDecimal("10.00"),
                12,
                RepaymentFrequency.WEEKLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of()
        );

        LoanProjectionResult result = calculator.calculate(input);

        assertThat(result.schedule()).hasSize(52);
        assertThat(result.schedule().getFirst().paymentDate()).isEqualTo(LocalDate.of(2026, 7, 8));
        assertThat(result.schedule().get(1).paymentDate()).isEqualTo(LocalDate.of(2026, 7, 15));
        assertThat(result.schedule().getLast().closingBalance()).isEqualByComparingTo("0.00");
    }

    @Test
    void shouldKeepBasePaymentStrategyWhenRateChanges() {
        LoanProjectionInput input = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.BIWEEKLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of(new InterestRateAdjustment(
                        LocalDate.of(2028, 1, 21),
                        new BigDecimal("13.25"),
                        RateAdjustmentStrategy.KEEP_PAYMENT,
                        null
                ))
        );

        LoanProjectionResult result = calculator.calculate(input);

        AmortizationEntry beforeAdjustment = result.schedule().stream()
                .filter(entry -> entry.paymentDate().isBefore(LocalDate.of(2028, 1, 21)))
                .reduce((first, second) -> second)
                .orElseThrow();
        AmortizationEntry afterAdjustment = result.schedule().stream()
                .filter(entry -> !entry.paymentDate().isBefore(LocalDate.of(2028, 1, 21)))
                .findFirst()
                .orElseThrow();

        assertThat(afterAdjustment.scheduledPaymentAmount()).isEqualByComparingTo(beforeAdjustment.scheduledPaymentAmount());
        assertThat(afterAdjustment.appliedAnnualInterestRate()).isEqualByComparingTo("13.2500");
    }

    @Test
    void shouldCapPaymentIncreaseAndExtendScheduleWhenConfigured() {
        LoanProjectionInput input = new LoanProjectionInput(
                new BigDecimal("250000.00"),
                new BigDecimal("11.75"),
                60,
                RepaymentFrequency.MONTHLY,
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                List.of(),
                List.of(),
                List.of(new InterestRateAdjustment(
                        LocalDate.of(2028, 1, 1),
                        new BigDecimal("18.00"),
                        RateAdjustmentStrategy.RECALCULATE_PAYMENT_WITH_CAP,
                        new BigDecimal("5.00")
                ))
        );

        LoanProjectionResult result = calculator.calculate(input);

        AmortizationEntry beforeAdjustment = result.schedule().stream()
                .filter(entry -> entry.paymentDate().equals(LocalDate.of(2027, 12, 1)))
                .findFirst()
                .orElseThrow();
        AmortizationEntry afterAdjustment = result.schedule().stream()
                .filter(entry -> entry.paymentDate().equals(LocalDate.of(2028, 1, 1)))
                .findFirst()
                .orElseThrow();

        assertThat(afterAdjustment.scheduledPaymentAmount()).isEqualByComparingTo(
                beforeAdjustment.scheduledPaymentAmount().multiply(new BigDecimal("1.05")).setScale(2, java.math.RoundingMode.HALF_UP)
        );
        assertThat(result.schedule().size()).isGreaterThan(60);
    }
}
