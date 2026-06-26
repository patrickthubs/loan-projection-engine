package za.co.patrick.loanprojection.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "schedule_entry")
public class ScheduleEntryEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projection_id", nullable = false)
    private LoanProjectionEntity projection;

    @Column(name = "installment_number", nullable = false)
    private int installmentNumber;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "applied_annual_interest_rate", nullable = false, precision = 7, scale = 4)
    private BigDecimal appliedAnnualInterestRate;

    @Column(name = "opening_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal openingBalance;

    @Column(name = "scheduled_payment_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal scheduledPaymentAmount;

    @Column(name = "extra_payment_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal extraPaymentAmount;

    @Column(name = "total_payment_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalPaymentAmount;

    @Column(name = "principal_portion", nullable = false, precision = 19, scale = 2)
    private BigDecimal principalPortion;

    @Column(name = "interest_portion", nullable = false, precision = 19, scale = 2)
    private BigDecimal interestPortion;

    @Column(name = "closing_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal closingBalance;

    protected ScheduleEntryEntity() {
    }

    public static ScheduleEntryEntity create(
            UUID id,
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
        ScheduleEntryEntity entity = new ScheduleEntryEntity();
        entity.id = id;
        entity.installmentNumber = installmentNumber;
        entity.paymentDate = paymentDate;
        entity.appliedAnnualInterestRate = appliedAnnualInterestRate;
        entity.openingBalance = openingBalance;
        entity.scheduledPaymentAmount = scheduledPaymentAmount;
        entity.extraPaymentAmount = extraPaymentAmount;
        entity.totalPaymentAmount = totalPaymentAmount;
        entity.principalPortion = principalPortion;
        entity.interestPortion = interestPortion;
        entity.closingBalance = closingBalance;
        return entity;
    }

    void attachTo(LoanProjectionEntity projection) {
        this.projection = projection;
    }

    public int getInstallmentNumber() {
        return installmentNumber;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public BigDecimal getAppliedAnnualInterestRate() {
        return appliedAnnualInterestRate;
    }

    public BigDecimal getScheduledPaymentAmount() {
        return scheduledPaymentAmount;
    }

    public BigDecimal getExtraPaymentAmount() {
        return extraPaymentAmount;
    }

    public BigDecimal getTotalPaymentAmount() {
        return totalPaymentAmount;
    }

    public BigDecimal getPrincipalPortion() {
        return principalPortion;
    }

    public BigDecimal getInterestPortion() {
        return interestPortion;
    }

    public BigDecimal getClosingBalance() {
        return closingBalance;
    }
}
