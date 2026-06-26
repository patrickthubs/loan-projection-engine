package za.co.patrick.loanprojection.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import za.co.patrick.loanprojection.domain.RateAdjustmentStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "interest_rate_adjustment")
public class InterestRateAdjustmentEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projection_id", nullable = false)
    private LoanProjectionEntity projection;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "annual_interest_rate", nullable = false, precision = 7, scale = 4)
    private BigDecimal annualInterestRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "strategy", nullable = false, length = 32)
    private RateAdjustmentStrategy strategy;

    @Column(name = "payment_change_cap_percent", precision = 7, scale = 4)
    private BigDecimal paymentChangeCapPercent;

    protected InterestRateAdjustmentEntity() {
    }

    public static InterestRateAdjustmentEntity create(
            UUID id,
            LocalDate effectiveDate,
            BigDecimal annualInterestRate,
            RateAdjustmentStrategy strategy,
            BigDecimal paymentChangeCapPercent
    ) {
        InterestRateAdjustmentEntity entity = new InterestRateAdjustmentEntity();
        entity.id = id;
        entity.effectiveDate = effectiveDate;
        entity.annualInterestRate = annualInterestRate;
        entity.strategy = strategy;
        entity.paymentChangeCapPercent = paymentChangeCapPercent;
        return entity;
    }

    void attachTo(LoanProjectionEntity projection) {
        this.projection = projection;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public RateAdjustmentStrategy getStrategy() {
        return strategy;
    }

    public BigDecimal getPaymentChangeCapPercent() {
        return paymentChangeCapPercent;
    }
}
