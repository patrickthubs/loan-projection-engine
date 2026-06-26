package za.co.patrick.loanprojection.api;

public record ProjectionExportOptions(
        boolean includeSummary,
        boolean includeSchedule,
        Integer fromInstallment,
        Integer toInstallment
) {
    public ProjectionExportOptions {
        if (!includeSummary && !includeSchedule) {
            throw new IllegalArgumentException("At least one export section must be included.");
        }
        if (fromInstallment != null && fromInstallment < 1) {
            throw new IllegalArgumentException("fromInstallment must be greater than zero.");
        }
        if (toInstallment != null && toInstallment < 1) {
            throw new IllegalArgumentException("toInstallment must be greater than zero.");
        }
        if (fromInstallment != null && toInstallment != null && fromInstallment > toInstallment) {
            throw new IllegalArgumentException("fromInstallment must not be greater than toInstallment.");
        }
    }
}

