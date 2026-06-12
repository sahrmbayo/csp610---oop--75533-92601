package smartlib.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

public class DefaultLoanService implements LoanService {

    private final Repository<Loan, String> loanRepository;

    public DefaultLoanService(Repository<Loan, String> loanRepository) {
        this.loanRepository = loanRepository;
    }

    @Override
    public Loan createLoan(Member member, Book book) {
        if (!canBorrow(member)) {
            throw new IllegalStateException("Member cannot borrow because outstanding fine is above the allowed limit.");
        }

        if (!book.isAvailable()) {
            throw new IllegalStateException("Book is not available.");
        }

        BorrowingPolicy policy = BorrowingPolicyFactory.getPolicy(member.membershipType());

        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(policy.loanDurationDays());

        Loan loan = new Loan(
                UUID.randomUUID().toString(),
                book,
                member,
                loanDate,
                dueDate
        );

        book.borrowCopy();
        loanRepository.save(loan);

        return loan;
    }

    @Override
    public Loan returnLoan(String loanID) {
        Loan loan = loanRepository.findById(loanID)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanID));

        loan.markReturned(LocalDate.now());
        loan.book().returnCopy();

        calculateFine(loanID).ifPresent(fine -> loan.member().addFine(fine.amount()));

        loanRepository.save(loan);

        return loan;
    }

    @Override
    public Optional<Fine> calculateFine(String loanID) {
        Loan loan = loanRepository.findById(loanID)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanID));

        LocalDate returnDate = loan.returnDate() != null ? loan.returnDate() : LocalDate.now();

        if (!returnDate.isAfter(loan.dueDate())) {
            return Optional.empty();
        }

        long overdueDays = ChronoUnit.DAYS.between(loan.dueDate(), returnDate);

        BorrowingPolicy policy = BorrowingPolicyFactory.getPolicy(loan.member().membershipType());

        double amount = overdueDays * policy.dailyFineRate();

        Fine fine = new Fine(
                UUID.randomUUID().toString(),
                loan,
                amount,
                "Overdue return: " + overdueDays + " day(s) late"
        );

        return Optional.of(fine);
    }

    @Override
    public boolean canBorrow(Member member) {
        if (member.outstandingFine() > 10.00) {
            return false;
        }

        BorrowingPolicy policy = BorrowingPolicyFactory.getPolicy(member.membershipType());

        long activeLoans = loanRepository.findAll()
                .stream()
                .filter(loan -> loan.member().memberID().equals(member.memberID()))
                .filter(loan -> loan.status() == LoanStatus.ACTIVE)
                .count();

        return activeLoans < policy.maxBorrowLimit();
    }
}