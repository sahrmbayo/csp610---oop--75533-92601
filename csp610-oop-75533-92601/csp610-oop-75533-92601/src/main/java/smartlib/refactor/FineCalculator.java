package smartlib.refactor;

import smartlib.domain.Loan;

/**
 * Calculates the fine for a returned loan.
 */
public interface FineCalculator {
    double calculateFine(Loan loan);
}