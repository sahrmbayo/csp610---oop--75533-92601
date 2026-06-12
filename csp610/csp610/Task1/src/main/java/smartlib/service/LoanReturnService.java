package smartlib.service;

import smartlib.domain.Loan;
import smartlib.domain.Fine;

/**
 * Service responsible for processing book returns.
 * Follows Single Responsibility Principle - only handles loan return logic.
 */
public interface LoanReturnService {
    /**
     * Processes the return of a loan and calculates any applicable fine.
     * 
     * @param loanId The ID of the loan to return
     * @return The calculated fine (if any)
     */
    Fine processReturn(String loanId);
}