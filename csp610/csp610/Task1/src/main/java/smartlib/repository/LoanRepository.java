package smartlib.repository;

import smartlib.domain.Loan;
import java.util.List;
import java.util.Optional;

public interface LoanRepository {
    void save(Loan loan);
    Optional<Loan> findById(String loanId);
    List<Loan> findByMemberId(String memberId);
    List<Loan> findAll();
    void update(Loan loan);
}
