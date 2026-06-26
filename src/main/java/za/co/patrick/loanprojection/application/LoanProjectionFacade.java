package za.co.patrick.loanprojection.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.co.patrick.loanprojection.api.CompareLoanProjectionsRequest;
import za.co.patrick.loanprojection.api.ComparisonScenarioRequest;
import za.co.patrick.loanprojection.api.CreateLoanProjectionRequest;
import za.co.patrick.loanprojection.api.ExtraPaymentRequest;
import za.co.patrick.loanprojection.api.ExtraPaymentResponse;
import za.co.patrick.loanprojection.api.InterestRateAdjustmentRequest;
import za.co.patrick.loanprojection.api.InterestRateAdjustmentResponse;
import za.co.patrick.loanprojection.api.LoanProjectionDetailResponse;
import za.co.patrick.loanprojection.api.LoanProjectionSummaryResponse;
import za.co.patrick.loanprojection.api.RecurringExtraPaymentRequest;
import za.co.patrick.loanprojection.api.RecurringExtraPaymentResponse;
import za.co.patrick.loanprojection.api.ScheduleEntryResponse;
import za.co.patrick.loanprojection.api.ScenarioComparisonDeltaResponse;
import za.co.patrick.loanprojection.api.ScenarioComparisonResponse;
import za.co.patrick.loanprojection.domain.AmortizationEntry;
import za.co.patrick.loanprojection.domain.ExtraPayment;
import za.co.patrick.loanprojection.domain.InterestRateAdjustment;
import za.co.patrick.loanprojection.domain.LoanProjectionCalculator;
import za.co.patrick.loanprojection.domain.LoanProjectionInput;
import za.co.patrick.loanprojection.domain.LoanProjectionResult;
import za.co.patrick.loanprojection.domain.RecurringExtraPayment;
import za.co.patrick.loanprojection.infrastructure.ExtraPaymentEntity;
import za.co.patrick.loanprojection.infrastructure.InterestRateAdjustmentEntity;
import za.co.patrick.loanprojection.infrastructure.LoanProjectionEntity;
import za.co.patrick.loanprojection.infrastructure.LoanProjectionRepository;
import za.co.patrick.loanprojection.infrastructure.RecurringExtraPaymentEntity;
import za.co.patrick.loanprojection.infrastructure.ScheduleEntryEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class LoanProjectionFacade {

    private final LoanProjectionCalculator calculator;
    private final LoanProjectionRepository loanProjectionRepository;

    public LoanProjectionFacade(LoanProjectionCalculator calculator, LoanProjectionRepository loanProjectionRepository) {
        this.calculator = calculator;
        this.loanProjectionRepository = loanProjectionRepository;
    }

    @Transactional
    public LoanProjectionSummaryResponse createProjection(CreateLoanProjectionRequest request) {
        LoanProjectionInput input = toInput(request);
        LoanProjectionResult result = calculator.calculate(input);

        LoanProjectionEntity entity = LoanProjectionEntity.create(
                UUID.randomUUID(),
                request.principal(),
                request.annualInterestRate(),
                request.termMonths(),
                request.repaymentFrequency(),
                request.startDate(),
                defaultMoney(request.originationFee()),
                defaultMoney(request.monthlyServiceFee()),
                result.periodicInstallment(),
                result.totalRepayment(),
                result.totalInterest(),
                result.totalFees(),
                result.totalExtraPayments(),
                result.projectedPayoffDate()
        );

        for (ExtraPayment extraPayment : input.extraPayments()) {
            entity.addExtraPayment(ExtraPaymentEntity.create(
                    UUID.randomUUID(),
                    extraPayment.amount(),
                    extraPayment.paymentDate(),
                    extraPayment.description()
            ));
        }

        for (RecurringExtraPayment recurringExtraPayment : input.recurringExtraPayments()) {
            entity.addRecurringExtraPayment(RecurringExtraPaymentEntity.create(
                    UUID.randomUUID(),
                    recurringExtraPayment.amount(),
                    recurringExtraPayment.startDate(),
                    recurringExtraPayment.endDate(),
                    recurringExtraPayment.recurrenceFrequency(),
                    recurringExtraPayment.description()
            ));
        }

        for (InterestRateAdjustment interestRateAdjustment : input.interestRateAdjustments()) {
            entity.addInterestRateAdjustment(InterestRateAdjustmentEntity.create(
                    UUID.randomUUID(),
                    interestRateAdjustment.effectiveDate(),
                    interestRateAdjustment.annualInterestRate(),
                    interestRateAdjustment.strategy(),
                    interestRateAdjustment.paymentChangeCapPercent()
            ));
        }

        for (AmortizationEntry entry : result.schedule()) {
            entity.addScheduleEntry(ScheduleEntryEntity.create(
                    UUID.randomUUID(),
                    entry.installmentNumber(),
                    entry.paymentDate(),
                    entry.appliedAnnualInterestRate(),
                    entry.openingBalance(),
                    entry.scheduledPaymentAmount(),
                    entry.extraPaymentAmount(),
                    entry.totalPaymentAmount(),
                    entry.principalPortion(),
                    entry.interestPortion(),
                    entry.closingBalance()
            ));
        }

        LoanProjectionEntity saved = loanProjectionRepository.save(entity);
        return toSummary(saved);
    }

    @Transactional(readOnly = true)
    public LoanProjectionDetailResponse getProjection(UUID projectionId) {
        LoanProjectionEntity entity = loanProjectionRepository.findById(projectionId)
                .orElseThrow(() -> new LoanProjectionNotFoundException(projectionId));
        return new LoanProjectionDetailResponse(
                toSummary(entity),
                entity.getExtraPayments().stream()
                        .map(extraPayment -> new ExtraPaymentResponse(
                                extraPayment.getAmount(),
                                extraPayment.getPaymentDate(),
                                extraPayment.getDescription()
                        ))
                        .toList(),
                entity.getRecurringExtraPayments().stream()
                        .map(recurringExtraPayment -> new RecurringExtraPaymentResponse(
                                recurringExtraPayment.getAmount(),
                                recurringExtraPayment.getStartDate(),
                                recurringExtraPayment.getEndDate(),
                                recurringExtraPayment.getRecurrenceFrequency(),
                                recurringExtraPayment.getDescription()
                        ))
                        .toList(),
                entity.getInterestRateAdjustments().stream()
                        .map(interestRateAdjustment -> new InterestRateAdjustmentResponse(
                                interestRateAdjustment.getEffectiveDate(),
                                interestRateAdjustment.getAnnualInterestRate(),
                                interestRateAdjustment.getStrategy(),
                                interestRateAdjustment.getPaymentChangeCapPercent()
                        ))
                        .toList(),
                entity.getScheduleEntries().stream()
                        .map(this::toSchedule)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public List<ScheduleEntryResponse> getSchedule(UUID projectionId) {
        LoanProjectionEntity entity = loanProjectionRepository.findById(projectionId)
                .orElseThrow(() -> new LoanProjectionNotFoundException(projectionId));
        return entity.getScheduleEntries().stream()
                .map(this::toSchedule)
                .toList();
    }

    public List<ScenarioComparisonResponse> compare(CompareLoanProjectionsRequest request) {
        List<ScenarioComparisonResponse> scenarios = request.scenarios().stream()
                .map(this::toComparisonScenario)
                .toList();
        LoanProjectionSummaryResponse baselineProjection = scenarios.getFirst().projection();
        return scenarios.stream()
                .map(scenario -> new ScenarioComparisonResponse(
                        scenario.scenarioName(),
                        scenario.projection(),
                        deltaAgainstBaseline(baselineProjection, scenario.projection(), scenario == scenarios.getFirst())
                ))
                .toList();
    }

    private LoanProjectionInput toInput(CreateLoanProjectionRequest request) {
        List<ExtraPayment> extraPayments = request.extraPayments() == null ? List.of() : request.extraPayments().stream()
                .map(this::toExtraPayment)
                .toList();
        List<RecurringExtraPayment> recurringExtraPayments = request.recurringExtraPayments() == null ? List.of() : request.recurringExtraPayments().stream()
                .map(this::toRecurringExtraPayment)
                .toList();
        List<InterestRateAdjustment> interestRateAdjustments = request.interestRateAdjustments() == null ? List.of() : request.interestRateAdjustments().stream()
                .map(this::toInterestRateAdjustment)
                .toList();

        return new LoanProjectionInput(
                request.principal(),
                request.annualInterestRate(),
                request.termMonths(),
                request.repaymentFrequency(),
                request.startDate(),
                defaultMoney(request.originationFee()),
                defaultMoney(request.monthlyServiceFee()),
                extraPayments,
                recurringExtraPayments,
                interestRateAdjustments
        );
    }

    private ExtraPayment toExtraPayment(ExtraPaymentRequest request) {
        return new ExtraPayment(request.amount(), request.paymentDate(), request.description());
    }

    private RecurringExtraPayment toRecurringExtraPayment(RecurringExtraPaymentRequest request) {
        return new RecurringExtraPayment(
                request.amount(),
                request.startDate(),
                request.endDate(),
                request.recurrenceFrequency(),
                request.description()
        );
    }

    private InterestRateAdjustment toInterestRateAdjustment(InterestRateAdjustmentRequest request) {
        return new InterestRateAdjustment(
                request.effectiveDate(),
                request.annualInterestRate(),
                request.strategy(),
                request.paymentChangeCapPercent()
        );
    }

    private LoanProjectionSummaryResponse toSummary(LoanProjectionEntity entity) {
        return new LoanProjectionSummaryResponse(
                entity.getId(),
                entity.getPrincipal(),
                entity.getAnnualInterestRate(),
                entity.getTermMonths(),
                entity.getRepaymentFrequency(),
                entity.getStartDate(),
                entity.getOriginationFee(),
                entity.getMonthlyServiceFee(),
                entity.getPeriodicInstallment(),
                entity.getTotalRepayment(),
                entity.getTotalInterest(),
                entity.getTotalFees(),
                entity.getTotalExtraPayments(),
                entity.getProjectedPayoffDate(),
                entity.getScheduleEntries().size()
        );
    }

    private ScheduleEntryResponse toSchedule(ScheduleEntryEntity entity) {
        return new ScheduleEntryResponse(
                entity.getInstallmentNumber(),
                entity.getPaymentDate(),
                entity.getAppliedAnnualInterestRate(),
                entity.getOpeningBalance(),
                entity.getScheduledPaymentAmount(),
                entity.getExtraPaymentAmount(),
                entity.getTotalPaymentAmount(),
                entity.getPrincipalPortion(),
                entity.getInterestPortion(),
                entity.getClosingBalance()
        );
    }

    private BigDecimal defaultMoney(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private ScenarioComparisonResponse toComparisonScenario(ComparisonScenarioRequest scenario) {
        LoanProjectionResult result = calculator.calculate(toInput(scenario.request()));
        LoanProjectionSummaryResponse summary = new LoanProjectionSummaryResponse(
                null,
                scenario.request().principal(),
                scenario.request().annualInterestRate(),
                scenario.request().termMonths(),
                scenario.request().repaymentFrequency(),
                scenario.request().startDate(),
                defaultMoney(scenario.request().originationFee()),
                defaultMoney(scenario.request().monthlyServiceFee()),
                result.periodicInstallment(),
                result.totalRepayment(),
                result.totalInterest(),
                result.totalFees(),
                result.totalExtraPayments(),
                result.projectedPayoffDate(),
                result.schedule().size()
        );
        return new ScenarioComparisonResponse(scenario.scenarioName(), summary, null);
    }

    private ScenarioComparisonDeltaResponse deltaAgainstBaseline(
            LoanProjectionSummaryResponse baseline,
            LoanProjectionSummaryResponse candidate,
            boolean baselineScenario
    ) {
        return new ScenarioComparisonDeltaResponse(
                baselineScenario,
                delta(candidate.periodicInstallment(), baseline.periodicInstallment()),
                delta(candidate.totalRepayment(), baseline.totalRepayment()),
                delta(candidate.totalInterest(), baseline.totalInterest()),
                delta(candidate.totalFees(), baseline.totalFees()),
                delta(candidate.totalExtraPayments(), baseline.totalExtraPayments()),
                candidate.scheduleLength() - baseline.scheduleLength(),
                java.time.temporal.ChronoUnit.DAYS.between(baseline.projectedPayoffDate(), candidate.projectedPayoffDate())
        );
    }

    private BigDecimal delta(BigDecimal candidate, BigDecimal baseline) {
        return candidate.subtract(baseline);
    }
}
