package za.co.patrick.loanprojection.infrastructure;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import za.co.patrick.loanprojection.domain.RecurrenceFrequency;
import za.co.patrick.loanprojection.domain.RepaymentFrequency;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "loan_projection")
public class LoanProjectionEntity {

    @Id
    private UUID id;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal principal;

    @Column(name = "annual_interest_rate", nullable = false, precision = 7, scale = 4)
    private BigDecimal annualInterestRate;

    @Column(name = "term_months", nullable = false)
    private int termMonths;

    @Enumerated(EnumType.STRING)
    @Column(name = "repayment_frequency", nullable = false, length = 32)
    private RepaymentFrequency repaymentFrequency;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "origination_fee", nullable = false, precision = 19, scale = 2)
    private BigDecimal originationFee;

    @Column(name = "monthly_service_fee", nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyServiceFee;

    @Column(name = "periodic_installment", nullable = false, precision = 19, scale = 2)
    private BigDecimal periodicInstallment;

    @Column(name = "total_repayment", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalRepayment;

    @Column(name = "total_interest", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalInterest;

    @Column(name = "total_fees", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalFees;

    @Column(name = "total_extra_payments", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalExtraPayments;

    @Column(name = "projected_payoff_date", nullable = false)
    private LocalDate projectedPayoffDate;

    @OneToMany(mappedBy = "projection", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("paymentDate asc")
    private List<ExtraPaymentEntity> extraPayments = new ArrayList<>();

    @OneToMany(mappedBy = "projection", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startDate asc")
    private List<RecurringExtraPaymentEntity> recurringExtraPayments = new ArrayList<>();

    @OneToMany(mappedBy = "projection", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("effectiveDate asc")
    private List<InterestRateAdjustmentEntity> interestRateAdjustments = new ArrayList<>();

    @OneToMany(mappedBy = "projection", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("installmentNumber asc")
    private List<ScheduleEntryEntity> scheduleEntries = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected LoanProjectionEntity() {
    }

    public static LoanProjectionEntity create(
            UUID id,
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
            LocalDate projectedPayoffDate
    ) {
        LoanProjectionEntity entity = new LoanProjectionEntity();
        entity.id = id;
        entity.principal = principal;
        entity.annualInterestRate = annualInterestRate;
        entity.termMonths = termMonths;
        entity.repaymentFrequency = repaymentFrequency;
        entity.startDate = startDate;
        entity.originationFee = originationFee;
        entity.monthlyServiceFee = monthlyServiceFee;
        entity.periodicInstallment = periodicInstallment;
        entity.totalRepayment = totalRepayment;
        entity.totalInterest = totalInterest;
        entity.totalFees = totalFees;
        entity.totalExtraPayments = totalExtraPayments;
        entity.projectedPayoffDate = projectedPayoffDate;
        return entity;
    }

    public void addExtraPayment(ExtraPaymentEntity extraPayment) {
        extraPayment.attachTo(this);
        extraPayments.add(extraPayment);
    }

    public void addRecurringExtraPayment(RecurringExtraPaymentEntity recurringExtraPayment) {
        recurringExtraPayment.attachTo(this);
        recurringExtraPayments.add(recurringExtraPayment);
    }

    public void addInterestRateAdjustment(InterestRateAdjustmentEntity interestRateAdjustment) {
        interestRateAdjustment.attachTo(this);
        interestRateAdjustments.add(interestRateAdjustment);
    }

    public void addScheduleEntry(ScheduleEntryEntity scheduleEntry) {
        scheduleEntry.attachTo(this);
        scheduleEntries.add(scheduleEntry);
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getPrincipal() {
        return principal;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public int getTermMonths() {
        return termMonths;
    }

    public RepaymentFrequency getRepaymentFrequency() {
        return repaymentFrequency;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public BigDecimal getOriginationFee() {
        return originationFee;
    }

    public BigDecimal getMonthlyServiceFee() {
        return monthlyServiceFee;
    }

    public BigDecimal getPeriodicInstallment() {
        return periodicInstallment;
    }

    public BigDecimal getTotalRepayment() {
        return totalRepayment;
    }

    public BigDecimal getTotalInterest() {
        return totalInterest;
    }

    public BigDecimal getTotalFees() {
        return totalFees;
    }

    public BigDecimal getTotalExtraPayments() {
        return totalExtraPayments;
    }

    public LocalDate getProjectedPayoffDate() {
        return projectedPayoffDate;
    }

    public List<ExtraPaymentEntity> getExtraPayments() {
        return extraPayments;
    }

    public List<RecurringExtraPaymentEntity> getRecurringExtraPayments() {
        return recurringExtraPayments;
    }

    public List<InterestRateAdjustmentEntity> getInterestRateAdjustments() {
        return interestRateAdjustments;
    }

    public List<ScheduleEntryEntity> getScheduleEntries() {
        return scheduleEntries;
    }
}
