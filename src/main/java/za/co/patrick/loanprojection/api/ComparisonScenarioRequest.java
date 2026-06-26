package za.co.patrick.loanprojection.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ComparisonScenarioRequest(
        @NotBlank
        String scenarioName,
        @NotNull
        @Valid
        CreateLoanProjectionRequest request
) {
}

