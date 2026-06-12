package smartlib.refactor;

import smartlib.domain.Loan;

import java.util.List;

/**
 * Abstraction for generating loan reports.
 */
public interface ReportGenerator {
    String generate(List<Loan> loans);
}