package za.co.patrick.loanprojection.api;

import jakarta.validation.constraints.NotNull;
import za.co.patrick.loanprojection.domain.RateAdjustmentStrategy;

public record InterestRateAdjustmentStrategyRequest(
        @NotNull
        RateAdjustmentStrategy strategy
) {
}

