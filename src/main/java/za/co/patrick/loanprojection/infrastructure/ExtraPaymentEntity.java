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
@Table(name = "extra_payment")
public class ExtraPaymentEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projection_id", nullable = false)
    private LoanProjectionEntity projection;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(length = 120)
    private String description;

    protected ExtraPaymentEntity() {
    }

    public static ExtraPaymentEntity create(UUID id, BigDecimal amount, LocalDate paymentDate, String description) {
        ExtraPaymentEntity entity = new ExtraPaymentEntity();
        entity.id = id;
        entity.amount = amount;
        entity.paymentDate = paymentDate;
        entity.description = description;
        return entity;
    }

    void attachTo(LoanProjectionEntity projection) {
        this.projection = projection;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getDescription() {
        return description;
    }
}

