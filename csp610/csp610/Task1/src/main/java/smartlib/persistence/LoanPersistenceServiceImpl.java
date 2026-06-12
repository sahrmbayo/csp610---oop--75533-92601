package smartlib.persistence;

import java.io.FileWriter;
import java.io.IOException;

/**
 * Implementation of LoanPersistenceService that handles file persistence.
 * Follows Single Responsibility Principle - only handles file persistence logic.
 */
public class LoanPersistenceServiceImpl implements LoanPersistenceService {
    
    @Override
    public void saveLoanReturn(String loanId, String status, double fineAmount) {
        // Persistence logic extracted from the original monolithic method
        try (FileWriter fw = new FileWriter("loans.csv", true)) { // Append mode
            fw.write(loanId + "," + status + "," + fineAmount + "\n");
        } catch (IOException e) {
            // In a real application, we might use a proper logging framework
            e.printStackTrace();
        }
    }
}