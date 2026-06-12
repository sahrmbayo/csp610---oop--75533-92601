package smartlib.refactor;

import smartlib.domain.Loan;

import java.util.List;

/**
 * Generates a simple text report for console display.
 */
public class ConsoleReportGenerator implements ReportGenerator {

    @Override
    public String generate(List<Loan> loans) {
        StringBuilder report = new StringBuilder();

        report.append("SMARTLIB LOAN REPORT\n");
        report.append("====================\n");

        for (Loan loan : loans) {
            report.append("Loan ID: ").append(loan.loanID()).append("\n")
                    .append("Member: ").append(loan.member().name()).append("\n")
                    .append("Book: ").append(loan.book().title()).append("\n")
                    .append("Status: ").append(loan.status()).append("\n")
                    .append("Due Date: ").append(loan.dueDate()).append("\n")
                    .append("Return Date: ").append(loan.returnDate()).append("\n")
                    .append("--------------------\n");
        }

        return report.toString();
    }
}