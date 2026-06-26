package za.co.patrick.loanprojection.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CompareLoanProjectionsRequest(
        @NotEmpty
        @Valid
        List<ComparisonScenarioRequest> scenarios
) {
}

