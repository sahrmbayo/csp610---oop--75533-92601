package smartlib.service;

import smartlib.domain.Fine;
import smartlib.domain.Loan;
import smartlib.repository.LoanRepository;
import smartlib.repository.FineRepository;

/**
 * Implementation of LoanReturnService that handles book returns.
 * Depends on abstractions (repositories) following Dependency Inversion Principle.
 */
public class LoanReturnServiceImpl implements LoanReturnService {
    
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    
    /**
     * Constructor injection of dependencies.
     * 
     * @param loanRepository Repository for loan operations
     * @param fineRepository Repository for fine operations
     */
    public LoanReturnServiceImpl(LoanRepository loanRepository, FineRepository fineRepository) {
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
    }
    
    @Override
    public Fine processReturn(String loanId) {
        // Find the loan
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId));
        
        // Calculate fine based on loan duration
        double fineAmount = calculateFine(loan);
        
        // Create and save fine if applicable
        if (fineAmount > 0) {
            Fine fine = new Fine(loan, fineAmount, "Late return");
            fineRepository.save(fine);
            return fine;
        }
        
        return null;
    }
    
    /**
     * Calculates the fine for a loan based on days overdue.
     * Extracted from the original monolithic method to follow Single Responsibility Principle.
     * 
     * @param loan The loan to calculate fine for
     * @return The fine amount
     */
    private double calculateFine(Loan loan) {
        // In a real implementation, this would use proper date arithmetic
        // For now, we'll use a simplified calculation
        long daysOverdue = 0; // Placeholder - would be calculated from loan dates
        if (daysOverdue > 14) {
            return (daysOverdue - 14) * 0.50;
        }
        return 0;
    }
}