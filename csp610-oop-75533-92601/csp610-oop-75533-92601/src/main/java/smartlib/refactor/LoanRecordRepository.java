package smartlib.refactor;

import smartlib.domain.Loan;

import java.util.Optional;

/**
 * Repository abstraction for loan records.
 */
public interface LoanRecordRepository {
    Optional<Loan> findById(String loanID);

    void save(Loan loan);
}