package smartlib;

import smartlib.domain.Loan;
import smartlib.domain.Fine;
import smartlib.notification.NotificationService;
import smartlib.repository.LoanRepository;
import smartlib.repository.FineRepository;
import smartlib.service.LoanReturnService;
import smartlib.persistence.LoanPersistenceService;

/**
 * Refactored LibraryManager class that follows SOLID principles.
 * Responsibilities are separated into different services following Single Responsibility Principle.
 * Dependencies are injected following Dependency Inversion Principle.
 */
public class LibraryManagerRefactored {
    
    private final LoanReturnService loanReturnService;
    private final NotificationService notificationService;
    private final LoanPersistenceService loanPersistenceService;
    
    /**
     * Constructor injection of all dependencies.
     * This makes the class easy to test and follows Dependency Inversion Principle.
     * 
     * @param loanReturnService Service for processing loan returns
     * @param notificationService Service for sending notifications
     * @param loanPersistenceService Service for persisting loan data
     */
    public LibraryManagerRefactored(
            LoanReturnService loanReturnService,
            NotificationService notificationService,
            LoanPersistenceService loanPersistenceService) {
        this.loanReturnService = loanReturnService;
        this.notificationService = notificationService;
        this.loanPersistenceService = loanPersistenceService;
    }
    
    /**
     * Processes the return of a book.
     * This method now only orchestrates the process by calling the appropriate services.
     * Each service has a single responsibility.
     * 
     * @param loanId The ID of the loan to return
     */
    public void returnBook(String loanId) {
        // Process the loan return and calculate fine
        Fine fine = loanReturnService.processReturn(loanId);
        
        // Send notification to member
        // In a real implementation, we would get the member from the loan
        // For now, we'll just send a generic notification
        notificationService.sendNotification(null, "Your book has been returned");
        
        // Persist the loan return information
        if (fine != null) {
            loanPersistenceService.saveLoanReturn(loanId, "RETURNED", fine.getAmount());
        } else {
            loanPersistenceService.saveLoanReturn(loanId, "RETURNED", 0.0);
        }
    }
}