package smartlib;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Original LibraryManager class violating SOLID principles.
 * This class does too many things and violates multiple SOLID principles.
 */
public class LibraryManager {
    private List<Object[]> books = new ArrayList<>();
    private List<Object[]> members = new ArrayList<>();
    
    // Saves to file AND sends email AND calculates fine
    public void returnBook(String loanId) {
        // ... locate loan in books array ...
        double fine = 0;
        long days = /* hard-coded date arithmetic */ 0;
        if (days > 14) fine = (days - 14) * 0.50;
        
        // Email logic embedded directly here
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        // ... JavaMail boilerplate ...
        System.out.println("Email sent to member");
        
        // Persistence logic embedded directly here
        try (FileWriter fw = new FileWriter("loans.csv")) {
            fw.write(loanId + ",RETURNED," + fine + "\n");
        } catch (IOException e) { e.printStackTrace(); }
    }
    
    public double calculateFine(String loanId) {
        // Duplicated date logic from returnBook()
        long days = /* same hard-coded arithmetic */ 0;
        return days > 14 ? (days - 14) * 0.50 : 0;
    }
    
    // PDF report, CSV export, and console print all in one method
    public void generateReport(String format) {
        if (format.equals("PDF")) { /* iText logic */ }
        else if (format.equals("CSV")) { /* CSV logic */ }
        else { /* console logic */ }
    }
}