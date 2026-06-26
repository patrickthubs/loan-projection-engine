package za.co.patrick.loanprojection.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoanProjectionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateProjectionAndLoadItsSchedule() throws Exception {
        String requestBody = """
                {
                  "principal": 250000.00,
                  "annualInterestRate": 11.75,
                  "termMonths": 60,
                  "repaymentFrequency": "MONTHLY",
                  "startDate": "2026-07-01",
                  "originationFee": 1500.00,
                  "monthlyServiceFee": 25.00,
                  "interestRateAdjustments": [
                    {
                      "effectiveDate": "2028-01-01",
                      "annualInterestRate": 13.25,
                      "strategy": "RECALCULATE_PAYMENT",
                      "paymentChangeCapPercent": null
                    }
                  ],
                  "recurringExtraPayments": [
                    {
                      "amount": 750.00,
                      "startDate": "2026-10-01",
                      "endDate": "2027-03-01",
                      "recurrenceFrequency": "MONTHLY",
                      "description": "Side hustle surplus"
                    }
                  ],
                  "extraPayments": [
                    {
                      "amount": 5000.00,
                      "paymentDate": "2027-01-01",
                      "description": "Tax refund"
                    }
                  ]
                }
                """;

        String location = mockMvc.perform(post("/api/v1/loan-projections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectionId").exists())
                .andExpect(jsonPath("$.scheduleLength").isNumber())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalFees").value(3000.00))
                .andExpect(jsonPath("$.summary.totalExtraPayments").value(9500.00))
                .andExpect(jsonPath("$.extraPayments[0].amount").value(5000.00))
                .andExpect(jsonPath("$.recurringExtraPayments[0].amount").value(750.00))
                .andExpect(jsonPath("$.interestRateAdjustments[0].annualInterestRate").value(13.25))
                .andExpect(jsonPath("$.interestRateAdjustments[0].strategy").value("RECALCULATE_PAYMENT"))
                .andExpect(jsonPath("$.interestRateAdjustments[0].paymentChangeCapPercent").doesNotExist())
                .andExpect(jsonPath("$.schedule[0].installmentNumber").value(1));

        mockMvc.perform(get("%s/schedule".formatted(location)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].installmentNumber").value(1))
                .andExpect(jsonPath("$[0].appliedAnnualInterestRate").value(11.75));

        mockMvc.perform(get("%s/export?format=CSV&includeSummary=false&includeSchedule=true&fromInstallment=2&toInstallment=4".formatted(location)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".csv")))
                .andExpect(content().contentType("text/csv"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("installmentNumber,paymentDate")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("projectionId,principal"))));

        mockMvc.perform(get("%s/export?format=PDF&includeSummary=true&includeSchedule=true&fromInstallment=1&toInstallment=6".formatted(location)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".pdf")))
                .andExpect(content().contentType("application/pdf"));
    }

    @Test
    void shouldCompareScenariosWithoutPersistingThem() throws Exception {
        String requestBody = """
                {
                  "scenarios": [
                    {
                      "scenarioName": "baseline",
                      "request": {
                        "principal": 250000.00,
                        "annualInterestRate": 11.75,
                        "termMonths": 60,
                        "repaymentFrequency": "MONTHLY",
                        "startDate": "2026-07-01",
                        "recurringExtraPayments": [
                          {
                            "amount": 750.00,
                            "startDate": "2026-10-01",
                            "endDate": "2027-03-01",
                            "recurrenceFrequency": "MONTHLY"
                          }
                        ]
                      }
                    },
                    {
                      "scenarioName": "accelerated",
                      "request": {
                        "principal": 250000.00,
                        "annualInterestRate": 11.75,
                        "termMonths": 60,
                        "repaymentFrequency": "MONTHLY",
                        "startDate": "2026-07-01",
                        "interestRateAdjustments": [
                          {
                            "effectiveDate": "2028-01-01",
                            "annualInterestRate": 13.25,
                            "strategy": "RECALCULATE_PAYMENT_WITH_CAP",
                            "paymentChangeCapPercent": 5.00
                          }
                        ],
                        "extraPayments": [
                          {
                            "amount": 5000.00,
                            "paymentDate": "2027-01-01"
                          }
                        ]
                      }
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/loan-projections/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].scenarioName").value("baseline"))
                .andExpect(jsonPath("$[1].scenarioName").value("accelerated"))
                .andExpect(jsonPath("$[0].projection.projectionId").doesNotExist())
                .andExpect(jsonPath("$[0].delta.baseline").value(true))
                .andExpect(jsonPath("$[1].delta.baseline").value(false))
                .andExpect(jsonPath("$[1].delta.totalExtraPaymentsDelta").value(500.00))
                .andExpect(jsonPath("$[1].delta.totalInterestDelta").isNumber())
                .andExpect(jsonPath("$[1].projection.scheduleLength").isNumber());
    }

    @Test
    void shouldRejectInvalidPayload() throws Exception {
        String requestBody = """
                {
                  "principal": 0.00,
                  "annualInterestRate": -1.00,
                  "termMonths": 0,
                  "repaymentFrequency": "MONTHLY",
                  "startDate": "2026-07-01"
                }
                """;

        mockMvc.perform(post("/api/v1/loan-projections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }

    @Test
    void shouldSupportWeeklyProjectionCreation() throws Exception {
        String requestBody = """
                {
                  "principal": 52000.00,
                  "annualInterestRate": 10.00,
                  "termMonths": 12,
                  "repaymentFrequency": "WEEKLY",
                  "startDate": "2026-07-01"
                }
                """;

        mockMvc.perform(post("/api/v1/loan-projections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.repaymentFrequency").value("WEEKLY"))
                .andExpect(jsonPath("$.scheduleLength").value(52));
    }

    @Test
    void shouldRejectInvalidExportRange() throws Exception {
        String requestBody = """
                {
                  "principal": 52000.00,
                  "annualInterestRate": 10.00,
                  "termMonths": 12,
                  "repaymentFrequency": "WEEKLY",
                  "startDate": "2026-07-01"
                }
                """;

        String location = mockMvc.perform(post("/api/v1/loan-projections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        mockMvc.perform(get("%s/export?format=CSV&includeSummary=false&includeSchedule=false".formatted(location)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid loan projection request"));
    }
}
