package za.co.patrick.loanprojection.api;

import java.math.BigDecimal;

public record ScenarioComparisonDeltaResponse(
        boolean baseline,
        BigDecimal periodicInstallmentDelta,
        BigDecimal totalRepaymentDelta,
        BigDecimal totalInterestDelta,
        BigDecimal totalFeesDelta,
        BigDecimal totalExtraPaymentsDelta,
        int scheduleLengthDelta,
        long payoffDateDeltaDays
) {
}

