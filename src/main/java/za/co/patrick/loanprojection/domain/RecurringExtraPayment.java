package za.co.patrick.loanprojection.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecurringExtraPayment(
        BigDecimal amount,
        LocalDate startDate,
        LocalDate endDate,
        RecurrenceFrequency recurrenceFrequency,
        String description
) {
}

