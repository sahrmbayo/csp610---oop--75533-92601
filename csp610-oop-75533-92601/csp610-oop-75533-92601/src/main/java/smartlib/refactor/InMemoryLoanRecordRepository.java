package smartlib.refactor;

import smartlib.domain.Loan;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of LoanRecordRepository.
 * Useful for testing and demonstration.
 */
public class InMemoryLoanRecordRepository implements LoanRecordRepository {

    private final Map<String, Loan> loans = new HashMap<>();

    @Override
    public Optional<Loan> findById(String loanID) {
        return Optional.ofNullable(loans.get(loanID));
    }

    @Override
    public void save(Loan loan) {
        loans.put(loan.loanID(), loan);
    }
}