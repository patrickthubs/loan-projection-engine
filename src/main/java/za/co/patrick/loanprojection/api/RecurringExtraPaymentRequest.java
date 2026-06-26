package za.co.patrick.loanprojection.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import za.co.patrick.loanprojection.domain.RecurrenceFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecurringExtraPaymentRequest(
        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal amount,
        @NotNull
        LocalDate startDate,
        LocalDate endDate,
        @NotNull
        RecurrenceFrequency recurrenceFrequency,
        @Size(max = 120)
        String description
) {
}

