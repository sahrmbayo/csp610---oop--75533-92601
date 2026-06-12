package smartlib.domain;

import java.util.Optional;

/**
 * Loan lifecycle operations.
 */
public interface LoanService {
    Loan createLoan(Member member, Book book);

    Loan returnLoan(String loanID);

    Optional<Fine> calculateFine(String loanID);

    boolean canBorrow(Member member);
}