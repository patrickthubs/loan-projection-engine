package za.co.patrick.loanprojection.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExtraPayment(
        BigDecimal amount,
        LocalDate paymentDate,
        String description
) {
}

