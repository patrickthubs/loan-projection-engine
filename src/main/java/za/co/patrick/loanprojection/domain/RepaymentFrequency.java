package za.co.patrick.loanprojection.domain;

import java.time.LocalDate;

public enum RepaymentFrequency {
    MONTHLY(12) {
        @Override
        public LocalDate nextPaymentDate(LocalDate currentDate) {
            return currentDate.plusMonths(1);
        }
    },
    BIWEEKLY(26) {
        @Override
        public LocalDate nextPaymentDate(LocalDate currentDate) {
            return currentDate.plusWeeks(2);
        }
    },
    WEEKLY(52) {
        @Override
        public LocalDate nextPaymentDate(LocalDate currentDate) {
            return currentDate.plusWeeks(1);
        }
    };

    private final int periodsPerYear;

    RepaymentFrequency(int periodsPerYear) {
        this.periodsPerYear = periodsPerYear;
    }

    public int periodsPerYear() {
        return periodsPerYear;
    }

    public int periodsForTermMonths(int termMonths) {
        return Math.max(1, Math.round(termMonths * (periodsPerYear / 12.0f)));
    }

    public abstract LocalDate nextPaymentDate(LocalDate currentDate);

    public boolean alignsWith(LocalDate candidateDate, LocalDate expectedDate) {
        return !candidateDate.isBefore(expectedDate) && !candidateDate.isAfter(expectedDate);
    }
}
