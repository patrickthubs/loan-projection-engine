package za.co.patrick.loanprojection.api;

public record ScenarioComparisonResponse(
        String scenarioName,
        LoanProjectionSummaryResponse projection,
        ScenarioComparisonDeltaResponse delta
) {
}
