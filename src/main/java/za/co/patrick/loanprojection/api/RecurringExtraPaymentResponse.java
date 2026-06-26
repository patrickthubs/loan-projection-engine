package za.co.patrick.loanprojection.api;

import za.co.patrick.loanprojection.domain.RecurrenceFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecurringExtraPaymentResponse(
        BigDecimal amount,
        LocalDate startDate,
        LocalDate endDate,
        RecurrenceFrequency recurrenceFrequency,
        String description
) {
}

