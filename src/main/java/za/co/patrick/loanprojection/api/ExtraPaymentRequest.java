package za.co.patrick.loanprojection.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExtraPaymentRequest(
        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal amount,
        @NotNull
        LocalDate paymentDate,
        @Size(max = 120)
        String description
) {
}

