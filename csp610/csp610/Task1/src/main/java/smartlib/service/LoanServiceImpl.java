package smartlib.service;

import smartlib.domain.*;
import smartlib.notification.NotificationService;
import smartlib.policy.BorrowingPolicyFactory;
import smartlib.repository.FineRepository;
import smartlib.repository.LoanRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class LoanServiceImpl implements LoanService {

    private static final double MAX_OUTSTANDING_FINE = 10.0;

    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final NotificationService notificationService;

    // Constructor injection — Dependency Inversion Principle
    public LoanServiceImpl(LoanRepository loanRepository,
                           FineRepository fineRepository,
                           NotificationService notificationService) {
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.notificationService = notificationService;
    }

    @Override
    public Loan createLoan(Member member, Book book) {
        if (!canBorrow(member)) {
            throw new IllegalStateException(
                    "Member " + member.getName() + " cannot borrow: limit or fine exceeded.");
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book '" + book.getTitle() + "' is not available.");
        }

        BorrowingPolicy policy = BorrowingPolicyFactory.forMembershipType(member.getMembershipType());
        LocalDate dueDate = LocalDate.now().plusDays(policy.loanDurationDays());

        Loan loan = new Loan(book, member, LocalDate.now(), dueDate);
        book.decrementCopies();
        loanRepository.save(loan);

        notificationService.sendNotification(member,
                "Book '" + book.getTitle() + "' loaned. Due: " + dueDate);

        return loan;
    }

    @Override
    public Loan returnLoan(String loanID) {
        Loan loan = loanRepository.findById(loanID)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanID));

        loan.markReturned(LocalDate.now());
        loan.getBook().incrementCopies();
        loanRepository.update(loan);

        // Calculate and save fine if overdue
        calculateFine(loanID).ifPresent(fineRepository::save);

        notificationService.sendNotification(loan.getMember(),
                "Book '" + loan.getBook().getTitle() + "' returned successfully.");

        return loan;
    }

    @Override
    public Optional<Fine> calculateFine(String loanID) {
        return loanRepository.findById(loanID).flatMap(loan -> {
            BorrowingPolicy policy =
                    BorrowingPolicyFactory.forMembershipType(loan.getMember().getMembershipType());
            FineCalculator calculator = new FineCalculator(policy);
            double amount = calculator.calculate(loan);
            if (amount > 0) {
                Fine fine = new Fine(loan, amount, "Overdue return");
                return Optional.of(fine);
            }
            return Optional.empty();
        });
    }

    @Override
    public boolean canBorrow(Member member) {
        BorrowingPolicy policy = BorrowingPolicyFactory.forMembershipType(member.getMembershipType());
        List<Loan> activeLoans = loanRepository.findByMemberId(member.getMemberID())
                .stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                .toList();

        if (activeLoans.size() >= policy.maxBorrowLimit()) return false;

        double outstanding = fineRepository.findUnpaidByMemberId(member.getMemberID())
                .stream()
                .mapToDouble(Fine::getAmount)
                .sum();

        return outstanding <= MAX_OUTSTANDING_FINE;
    }
}
