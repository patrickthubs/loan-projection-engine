package za.co.patrick.loanprojection.application;

import java.util.UUID;

public class LoanProjectionNotFoundException extends RuntimeException {

    public LoanProjectionNotFoundException(UUID projectionId) {
        super("Loan projection with id '%s' was not found.".formatted(projectionId));
    }
}

