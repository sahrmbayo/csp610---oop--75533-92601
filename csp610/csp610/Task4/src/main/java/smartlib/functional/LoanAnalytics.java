package smartlib.functional;

import smartlib.domain.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class LoanAnalytics {

    private static final double DAILY_FINE_RATE = 0.50;

    public static final Predicate<Loan> IS_ACTIVE =
            l -> l.getStatus() == LoanStatus.ACTIVE;

    public static final Predicate<Loan> IS_RETURNED =
            l -> l.getStatus() == LoanStatus.RETURNED;

    public static final Predicate<Loan> IS_OVERDUE =
            l -> l.getStatus() == LoanStatus.OVERDUE;

    public static Predicate<Loan> isOverdueOn(LocalDate today) {
        return IS_ACTIVE.and(l -> today.isAfter(l.getDueDate()));
    }

    public static Predicate<Book> genreIs(String genre) {
        return b -> b.getGenre().equalsIgnoreCase(genre);
    }

    public static Function<Loan, Long> overdueDaysAt(LocalDate today) {
        return loan -> {
            if (today.isAfter(loan.getDueDate())) {
                return ChronoUnit.DAYS.between(loan.getDueDate(), today);
            }
            return 0L;
        };
    }

    public static Function<Loan, Double> calculatedFine(LocalDate today) {
        return loan -> overdueDaysAt(today).apply(loan) * DAILY_FINE_RATE;
    }

    public Map<MembershipType, Map<LoanStatus, List<Loan>>>
    groupByMembershipThenStatus(Collection<Loan> loans) {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getMember().getMembershipType(),
                        Collectors.groupingBy(Loan::getStatus)
                ));
    }

    public Map<String, Double> totalFinePerMember(Collection<Loan> loans,
                                                  LocalDate today) {
        return loans.stream()
                .filter(isOverdueOn(today))
                .collect(Collectors.groupingBy(
                        l -> l.getMember().getMemberID(),
                        Collectors.summingDouble(l -> calculatedFine(today).apply(l))
                ));
    }

    public Map<String, Long> uniqueBorrowersPerGenre(Collection<Loan> loans) {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getBook().getGenre(),
                        Collectors.mapping(
                                l -> l.getMember().getMemberID(),
                                Collectors.collectingAndThen(
                                        Collectors.toSet(),
                                        Set::size
                                )
                        )
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().longValue()
                ));
    }

    public Map<String, DoubleSummaryStatistics> fineStatsByMembershipType(
            Collection<Loan> loans, LocalDate today) {
        return loans.stream()
                .filter(isOverdueOn(today))
                .collect(Collectors.groupingBy(
                        l -> l.getMember().getMembershipType().name(),
                        Collectors.summarizingDouble(l -> calculatedFine(today).apply(l))
                ));
    }

    public List<Loan> overdueLoansOlderThanDays(Collection<Loan> loans,
                                                LocalDate today,
                                                long days) {
        return loans.stream()
                .filter(isOverdueOn(today))
                .filter(l -> ChronoUnit.DAYS.between(l.getDueDate(), today) > days)
                .sorted(Comparator.comparing(Loan::getDueDate))
                .collect(Collectors.toList());
    }

    public Optional<Map.Entry<String, Long>> mostActiveMember(Collection<Loan> loans) {
        return loans.stream()
                .filter(IS_ACTIVE)
                .collect(Collectors.groupingBy(
                        l -> l.getMember().getMemberID(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue());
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

    public List<Book> neverLoanedBooks(Collection<Book> books,
                                       Collection<Loan> loans) {
        Set<String> loanedIsbns = loans.stream()
                .map(l -> l.getBook().getIsbn())
                .collect(Collectors.toSet());

        return books.stream()
                .filter(b -> !loanedIsbns.contains(b.getIsbn()))
                .collect(Collectors.toList());
    }

    public double averageLoanDurationDays(Collection<Loan> loans) {
        return loans.stream()
                .filter(IS_RETURNED)
                .filter(l -> l.getReturnDate() != null)
                .mapToLong(l -> ChronoUnit.DAYS.between(l.getLoanDate(), l.getReturnDate()))
                .average()
                .orElse(0.0);
    }

    public Map<String, List<Book>> booksBorrowedByMember(Collection<Loan> loans) {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getMember().getMemberID(),
                        Collectors.mapping(Loan::getBook, Collectors.toList())
                ));
    }

    public Map<Integer, Long> loanCountByYear(Collection<Loan> loans) {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getLoanDate().getYear(),
                        Collectors.counting()
                ));
    }

    public List<Member> membersEligibleToBorrow(Collection<Member> members,
                                                Collection<Fine> fines) {
        Set<String> ineligible = fines.stream()
                .filter(f -> !f.isPaid())
                .collect(Collectors.groupingBy(
                        f -> f.getLoan().getMember().getMemberID(),
                        Collectors.summingDouble(Fine::getAmount)
                ))
                .entrySet().stream()
                .filter(e -> e.getValue() > 10.0)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        return members.stream()
                .filter(m -> !ineligible.contains(m.getMemberID()))
                .sorted(Comparator.comparing(Member::getName))
                .collect(Collectors.toList());
    }

    public Optional<Book> mostRecentlyBorrowedBook(Collection<Loan> loans) {
        return loans.stream()
                .max(Comparator.comparing(Loan::getLoanDate))
                .map(Loan::getBook);
    }

    public double totalFineRevenue(Collection<Fine> fines) {
        return fines.stream()
                .filter(Fine::isPaid)
                .mapToDouble(Fine::getAmount)
                .reduce(0.0, Double::sum);
    }

    public Map<LoanStatus, Long> loanStatusDistribution(Collection<Loan> loans) {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        Loan::getStatus,
                        Collectors.counting()
                ));
    }

    public List<String> memberIdsSortedByTotalFineDesc(Collection<Loan> loans,
                                                       LocalDate today) {
        return totalFinePerMember(loans, today).entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    public Map<String, Double> avgPublicationYearByGenre(Collection<Book> books) {
        return books.stream()
                .collect(Collectors.groupingBy(
                        Book::getGenre,
                        Collectors.averagingInt(Book::getYearPublished)
                ));
    }

    public long countLoansInDateRange(Collection<Loan> loans,
                                      LocalDate from,
                                      LocalDate to) {
        return loans.stream()
                .filter(l -> !l.getLoanDate().isBefore(from)
                        && !l.getLoanDate().isAfter(to))
                .count();
    }
}
