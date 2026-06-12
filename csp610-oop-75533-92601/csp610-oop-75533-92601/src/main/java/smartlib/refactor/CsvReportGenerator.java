package smartlib.refactor;

import smartlib.domain.Loan;

import java.util.List;

/**
 * Generates loan reports in CSV format.
 */
public class CsvReportGenerator implements ReportGenerator {

    @Override
    public String generate(List<Loan> loans) {
        StringBuilder csv = new StringBuilder();

        csv.append("loanID,member,book,status,dueDate,returnDate\n");

        for (Loan loan : loans) {
            csv.append(loan.loanID()).append(",")
                    .append(loan.member().name()).append(",")
                    .append(loan.book().title()).append(",")
                    .append(loan.status()).append(",")
                    .append(loan.dueDate()).append(",")
                    .append(loan.returnDate()).append("\n");
        }

        return csv.toString();
    }
}