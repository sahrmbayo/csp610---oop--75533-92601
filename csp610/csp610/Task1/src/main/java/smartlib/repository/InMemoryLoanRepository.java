package smartlib.repository;

import smartlib.domain.Loan;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLoanRepository implements LoanRepository {
    private final Map<String, Loan> store = new ConcurrentHashMap<>();

    @Override public void save(Loan loan) { store.put(loan.getLoanID(), loan); }

    @Override
    public Optional<Loan> findById(String loanId) {
        return Optional.ofNullable(store.get(loanId));
    }

    @Override
    public List<Loan> findByMemberId(String memberId) {
        return store.values().stream()
                .filter(l -> l.getMember().getMemberID().equals(memberId))
                .toList();
    }

    @Override public List<Loan> findAll() { return List.copyOf(store.values()); }

    @Override public void update(Loan loan) { store.put(loan.getLoanID(), loan); }
}
