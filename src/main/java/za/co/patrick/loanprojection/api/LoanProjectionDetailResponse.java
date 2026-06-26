package za.co.patrick.loanprojection.api;

import java.util.List;

public record LoanProjectionDetailResponse(
        LoanProjectionSummaryResponse summary,
        List<ExtraPaymentResponse> extraPayments,
        List<RecurringExtraPaymentResponse> recurringExtraPayments,
        List<InterestRateAdjustmentResponse> interestRateAdjustments,
        List<ScheduleEntryResponse> schedule
) {
}
