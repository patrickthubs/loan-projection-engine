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
import za.co.patrick.loanprojection.domain.RecurrenceFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "recurring_extra_payment")
public class RecurringExtraPaymentEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projection_id", nullable = false)
    private LoanProjectionEntity projection;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_frequency", nullable = false, length = 32)
    private RecurrenceFrequency recurrenceFrequency;

    @Column(length = 120)
    private String description;

    protected RecurringExtraPaymentEntity() {
    }

    public static RecurringExtraPaymentEntity create(
            UUID id,
            BigDecimal amount,
            LocalDate startDate,
            LocalDate endDate,
            RecurrenceFrequency recurrenceFrequency,
            String description
    ) {
        RecurringExtraPaymentEntity entity = new RecurringExtraPaymentEntity();
        entity.id = id;
        entity.amount = amount;
        entity.startDate = startDate;
        entity.endDate = endDate;
        entity.recurrenceFrequency = recurrenceFrequency;
        entity.description = description;
        return entity;
    }

    void attachTo(LoanProjectionEntity projection) {
        this.projection = projection;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public RecurrenceFrequency getRecurrenceFrequency() {
        return recurrenceFrequency;
    }

    public String getDescription() {
        return description;
    }
}

