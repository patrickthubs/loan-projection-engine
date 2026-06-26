package za.co.patrick.loanprojection.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExtraPaymentResponse(
        BigDecimal amount,
        LocalDate paymentDate,
        String description
) {
}

