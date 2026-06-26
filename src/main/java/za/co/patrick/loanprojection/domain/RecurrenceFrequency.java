package za.co.patrick.loanprojection.domain;

import java.time.LocalDate;

public enum RecurrenceFrequency {
    MONTHLY(1),
    QUARTERLY(3),
    YEARLY(12);

    private final int monthIncrement;

    RecurrenceFrequency(int monthIncrement) {
        this.monthIncrement = monthIncrement;
    }

    public LocalDate nextOccurrence(LocalDate currentDate) {
        return currentDate.plusMonths(monthIncrement);
    }
}

