package smartlib.functional;

import smartlib.domain.*;

import java.time.LocalDate;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class LibraryStreamService {

    public List<Book> findAvailableBooksSortedByTitle(Collection<Book> books) {
        return books.stream()
                .filter(Book::isAvailable)                 // filter
                .sorted(Comparator.comparing(Book::getTitle,
                        String.CASE_INSENSITIVE_ORDER))    // sorted
                .collect(Collectors.toUnmodifiableList()); // terminal
    }
    public List<String> findDistinctGenres(Collection<Book> books) {
        return books.stream()
                .map(Book::getGenre)   // map: Book → String
                .distinct()            // remove duplicates
                .sorted()              // alphabetical
                .collect(Collectors.toList());
    }
    public List<Book> searchBooks(Collection<Book> books, String keyword) {
        Objects.requireNonNull(keyword, "keyword must not be null");
        String lower = keyword.toLowerCase();

        Predicate<Book> titleMatch  = b -> b.getTitle().toLowerCase().contains(lower);
        Predicate<Book> authorMatch = b -> b.getAuthor().toLowerCase().contains(lower);
        Predicate<Book> genreMatch  = b -> b.getGenre().toLowerCase().contains(lower);

        return books.stream()
                .filter(titleMatch.or(authorMatch).or(genreMatch))
                .collect(Collectors.toList());
    }
    public Map<String, List<Book>> groupBooksByGenre(Collection<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(Book::getGenre));
    }
    public Map<Boolean, List<Book>> partitionByAvailability(Collection<Book> books) {
        return books.stream()
                .collect(Collectors.partitioningBy(Book::isAvailable));
    }
    public Optional<Book> findNewestBook(Collection<Book> books) {
        return books.stream()
                .max(Comparator.comparingInt(Book::getYearPublished));
    }
    public List<Book> topNBooksByAvailability(Collection<Book> books, int n) {
        if (n < 0) throw new IllegalArgumentException("n must be >= 0");
        return books.stream()
                .sorted(Comparator.comparingInt(Book::getAvailableCopies).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }
    public Map<String, Long> countBooksByGenre(Collection<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(Book::getGenre, Collectors.counting()));
    }
    public Map<MembershipType, List<Member>> groupMembersByType(
            Collection<Member> members) {
        return members.stream()
                .collect(Collectors.groupingBy(Member::getMembershipType));
    }
    public String memberNamesJoined(Collection<Member> members) {
        return members.stream()
                .map(Member::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.joining(", "));
    }
    public List<Member> membersJoinedAfter(Collection<Member> members,
                                           LocalDate cutoff) {
        Objects.requireNonNull(cutoff);
        return members.stream()
                .filter(m -> m.getJoinDate().isAfter(cutoff))
                .sorted(Comparator.comparing(Member::getJoinDate))
                .collect(Collectors.toList());
    }
    public Map<String, Member> buildMemberIndex(Collection<Member> members) {
        return members.stream()
                .collect(Collectors.toUnmodifiableMap(
                        Member::getMemberID,
                        Function.identity()
                ));
    }
    public List<Loan> findOverdueLoans(Collection<Loan> loans, LocalDate today) {
        Objects.requireNonNull(today);
        return loans.stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                .filter(l -> today.isAfter(l.getDueDate()))
                .sorted(Comparator.comparing(Loan::getDueDate))      // oldest overdue first
                .collect(Collectors.toList());
    }

    public double totalOutstandingFine(Collection<Loan> loans,
                                       LocalDate today,
                                       double dailyRate) {
        return loans.stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                .filter(l -> today.isAfter(l.getDueDate()))
                .mapToDouble(l -> {
                    long overdueDays = l.getDueDate().until(today).getDays();
                    return overdueDays * dailyRate;
                })
                .sum();
    }
    public Map<LoanStatus, List<Loan>> groupLoansByStatus(Collection<Loan> loans) {
        return loans.stream()
                .collect(Collectors.groupingBy(Loan::getStatus));
    }
    public List<Loan> loansForMember(Collection<Loan> loans, String memberID) {
        Objects.requireNonNull(memberID);
        return loans.stream()
                .filter(l -> l.getMember().getMemberID().equals(memberID))
                .collect(Collectors.toList());
    }
    public Map<String, Long> activeLoansCountPerMember(Collection<Loan> loans) {
        return loans.stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                .collect(Collectors.groupingBy(
                        l -> l.getMember().getMemberID(),
                        Collectors.counting()
                ));
    }
    public Optional<Member> memberWithMostActiveLoans(Collection<Loan> loans,
                                                      Collection<Member> members) {
        Map<String, Long> counts = activeLoansCountPerMember(loans);

        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .flatMap(e -> members.stream()
                        .filter(m -> m.getMemberID().equals(e.getKey()))
                        .findFirst());
    }
    public List<Book> booksCurrentlyOnLoan(Collection<Loan> loans) {
        return loans.stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                .map(Loan::getBook)
                .collect(Collectors.toList());
    }
    public double totalUnpaidFinesForMember(Collection<Fine> fines,
                                            String memberID) {
        Objects.requireNonNull(memberID);
        return fines.stream()
                .filter(f -> !f.isPaid())
                .filter(f -> f.getLoan().getMember().getMemberID().equals(memberID))
                .mapToDouble(Fine::getAmount)
                .sum();
    }
    public DoubleSummaryStatistics fineStatistics(Collection<Fine> fines) {
        return fines.stream()
                .collect(Collectors.summarizingDouble(Fine::getAmount));
    }
    public boolean isEligibleToBorrow(Collection<Fine> fines, String memberID) {
        double unpaid = totalUnpaidFinesForMember(fines, memberID);
        return unpaid <= 10.0;   // Business Rule 5
    }
    public Map<String, Double> avgPublicationYearByGenre(Collection<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(
                        Book::getGenre,
                        Collectors.averagingInt(Book::getYearPublished)
                ));
    }
    public String overdueLoansReport(Collection<Loan> loans, LocalDate today) {
        String body = loans.stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                .filter(l -> today.isAfter(l.getDueDate()))
                .sorted(Comparator.comparing(Loan::getDueDate))
                .map(l -> String.format("  [%s] %-30s | Member: %-20s | Due: %s",
                        l.getLoanID(),
                        l.getBook().getTitle(),
                        l.getMember().getName(),
                        l.getDueDate()))
                .collect(Collectors.joining("\n", "=== OVERDUE LOANS ===\n", "\n====================="));

        return body;
    }
    public List<Book> neverLoanedBooks(Collection<Book> books,
                                       Collection<Loan> loans) {
        // Step 1: collect all ISBNs that have ever been loaned
        Set<String> loanedIsbns = loans.stream()
                .map(l -> l.getBook().getIsbn())
                .collect(Collectors.toSet());

        // Step 2: filter books not in that set
        return books.stream()
                .filter(b -> !loanedIsbns.contains(b.getIsbn()))
                .collect(Collectors.toList());
    }
    public Map<String, Long> bookBorrowFrequency(Collection<Loan> loans) {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getBook().getIsbn(),
                        Collectors.counting()
                ));
    }
    public List<Book> topNMostBorrowedBooks(Collection<Loan> loans,
                                            Collection<Book> books,
                                            int topN) {
        Map<String, Book> bookIndex = books.stream()
                .collect(Collectors.toMap(Book::getIsbn, Function.identity()));

        return bookBorrowFrequency(loans).entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(topN)
                .map(e -> bookIndex.get(e.getKey()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    public int totalCopiesInCatalogue(Collection<Book> books) {
        return books.stream()
                .map(Book::getTotalCopies)
                .reduce(0, Integer::sum);   // reduce with identity + accumulator
    }
}
