package smartlib.persistence;

import smartlib.domain.Loan;

/**
 * Service responsible for persisting loan data to file.
 * Follows Single Responsibility Principle - only handles file persistence.
 */
public interface LoanPersistenceService {
    /**
     * Saves loan return information to a file.
     * 
     * @param loanId The ID of the loan
     * @param status The status of the loan (e.g., RETURNED)
     * @param fineAmount The fine amount (if any)
     */
    void saveLoanReturn(String loanId, String status, double fineAmount);
}