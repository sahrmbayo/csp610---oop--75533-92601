package smartlib.functional;

import smartlib.domain.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.*;
import java.util.function.*;

public class ReportGenerator {

    private static final double DAILY_FINE_RATE = 0.50;
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    private static final String LINE =
            "=".repeat(70);
    private static final String THIN =
            "-".repeat(70);

    private final LoanAnalytics analytics;

    public ReportGenerator() {
        this.analytics = new LoanAnalytics();
    }

    public ReportGenerator(LoanAnalytics analytics) {
        this.analytics = Objects.requireNonNull(analytics);
    }

    public String overdueLoansReport(Collection<Loan> loans, LocalDate today) {
        String rows = loans.stream()
                .filter(LoanAnalytics.isOverdueOn(today))
                .sorted(Comparator.comparing(Loan::getDueDate))
                .map(l -> {
                    long days = java.time.temporal.ChronoUnit.DAYS
                            .between(l.getDueDate(), today);
                    double fine = days * DAILY_FINE_RATE;
                    return String.format("  %-12s | %-28s | %-20s | %s | %3d days | $%.2f",
                            l.getLoanID(),
                            truncate(l.getBook().getTitle(), 28),
                            truncate(l.getMember().getName(), 20),
                            l.getDueDate().format(DATE_FMT),
                            days,
                            fine);
                })
                .collect(Collectors.joining("\n"));

        long count = loans.stream()
                .filter(LoanAnalytics.isOverdueOn(today))
                .count();

        double totalFine = loans.stream()
                .filter(LoanAnalytics.isOverdueOn(today))
                .mapToDouble(l -> {
                    long d = java.time.temporal.ChronoUnit.DAYS
                            .between(l.getDueDate(), today);
                    return d * DAILY_FINE_RATE;
                })
                .sum();

        return String.join("\n",
                LINE,
                "  OVERDUE LOANS REPORT — Generated: " + today.format(DATE_FMT),
                LINE,
                String.format("  %-12s | %-28s | %-20s | %-11s | %-9s | %s",
                        "Loan ID", "Title", "Member", "Due Date", "Days Over", "Fine"),
                THIN,
                rows.isEmpty() ? "  No overdue loans." : rows,
                THIN,
                String.format("  Total overdue: %d  |  Total fines outstanding: $%.2f",
                        count, totalFine),
                LINE
        );
    }

    public String memberSummaryReport(Collection<Member> members,
                                      Collection<Loan> loans,
                                      Collection<Fine> fines,
                                      LocalDate today) {
        Map<String, Long> activeCount = loans.stream()
                .filter(LoanAnalytics.IS_ACTIVE)
                .collect(Collectors.groupingBy(
                        l -> l.getMember().getMemberID(),
                        Collectors.counting()
                ));

        Map<String, Double> unpaidFines = fines.stream()
                .filter(f -> !f.isPaid())
                .collect(Collectors.groupingBy(
                        f -> f.getLoan().getMember().getMemberID(),
                        Collectors.summingDouble(Fine::getAmount)
                ));

        String rows = members.stream()
                .sorted(Comparator.comparing(Member::getName))
                .map(m -> {
                    long active = activeCount.getOrDefault(m.getMemberID(), 0L);
                    double owed  = unpaidFines.getOrDefault(m.getMemberID(), 0.0);
                    String eligible = owed > 10.0 ? "NO " : "YES";
                    return String.format("  %-12s | %-22s | %-9s | %6d | $%7.2f | %s",
                            m.getMemberID(),
                            truncate(m.getName(), 22),
                            m.getMembershipType().name(),
                            active,
                            owed,
                            eligible);
                })
                .collect(Collectors.joining("\n"));

        return String.join("\n",
                LINE,
                "  MEMBER SUMMARY REPORT — Generated: " + today.format(DATE_FMT),
                LINE,
                String.format("  %-12s | %-22s | %-9s | %6s | %-8s | %s",
                        "Member ID", "Name", "Type", "Active", "Owed", "Can Borrow"),
                THIN,
                rows.isEmpty() ? "  No members." : rows,
                LINE
        );
    }

    public String catalogueReport(Collection<Book> books) {
        Map<String, Long> byGenre = books.stream()
                .collect(Collectors.groupingBy(Book::getGenre, Collectors.counting()));

        long totalCopies = books.stream()
                .mapToLong(Book::getTotalCopies)
                .sum();

        long availCopies = books.stream()
                .mapToLong(Book::getAvailableCopies)
                .sum();

        String rows = books.stream()
                .sorted(Comparator.comparing(Book::getTitle,
                        String.CASE_INSENSITIVE_ORDER))
                .map(b -> String.format("  %-14s | %-30s | %-20s | %-15s | %d/%d",
                        b.getIsbn(),
                        truncate(b.getTitle(), 30),
                        truncate(b.getAuthor(), 20),
                        b.getGenre(),
                        b.getAvailableCopies(),
                        b.getTotalCopies()))
                .collect(Collectors.joining("\n"));

        String genreSummary = byGenre.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> String.format("    %-20s : %d", e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));

        return String.join("\n",
                LINE,
                "  CATALOGUE REPORT",
                LINE,
                String.format("  %-14s | %-30s | %-20s | %-15s | %s",
                        "ISBN", "Title", "Author", "Genre", "Available/Total"),
                THIN,
                rows.isEmpty() ? "  No books." : rows,
                THIN,
                "  Genre Breakdown:",
                genreSummary,
                THIN,
                String.format("  Total books: %d  |  Total copies: %d  |  Available: %d",
                        books.size(), totalCopies, availCopies),
                LINE
        );
    }

    public String finesReport(Collection<Fine> fines, LocalDate today) {
        DoubleSummaryStatistics stats = fines.stream()
                .collect(Collectors.summarizingDouble(Fine::getAmount));

        double totalPaid   = fines.stream().filter(Fine::isPaid)
                .mapToDouble(Fine::getAmount).sum();
        double totalUnpaid = fines.stream().filter(f -> !f.isPaid())
                .mapToDouble(Fine::getAmount).sum();

        String rows = fines.stream()
                .sorted(Comparator.comparingDouble(Fine::getAmount).reversed())
                .map(f -> String.format("  %-12s | %-20s | %-12s | $%7.2f | %s",
                        f.getFineID(),
                        truncate(f.getLoan().getMember().getName(), 20),
                        f.getLoan().getLoanID(),
                        f.getAmount(),
                        f.isPaid() ? "PAID (" + f.getPaidDate().format(DATE_FMT) + ")"
                                : "UNPAID"))
                .collect(Collectors.joining("\n"));

        return String.join("\n",
                LINE,
                "  FINES REPORT — Generated: " + today.format(DATE_FMT),
                LINE,
                String.format("  %-12s | %-20s | %-12s | %-8s | %s",
                        "Fine ID", "Member", "Loan ID", "Amount", "Status"),
                THIN,
                rows.isEmpty() ? "  No fines." : rows,
                THIN,
                String.format("  Count: %d  |  Min: $%.2f  |  Max: $%.2f  |  Avg: $%.2f",
                        (long) stats.getCount(), stats.getMin(),
                        stats.getMax(), stats.getAverage()),
                String.format("  Total Paid: $%.2f  |  Total Unpaid: $%.2f",
                        totalPaid, totalUnpaid),
                LINE
        );
    }

    public String topBorrowedBooksReport(Collection<Loan> loans,
                                         Collection<Book> books,
                                         int topN) {
        Map<String, Book> bookIndex = books.stream()
                .collect(Collectors.toMap(Book::getIsbn, Function.identity()));

        String rows = loans.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getBook().getIsbn(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(topN)
                .map(e -> {
                    Book b = bookIndex.get(e.getKey());
                    String title  = b != null ? b.getTitle()  : "Unknown";
                    String author = b != null ? b.getAuthor() : "Unknown";
                    return String.format("  %-14s | %-30s | %-20s | %5d borrows",
                            e.getKey(),
                            truncate(title, 30),
                            truncate(author, 20),
                            e.getValue());
                })
                .collect(Collectors.joining("\n"));

        return String.join("\n",
                LINE,
                "  TOP " + topN + " MOST BORROWED BOOKS",
                LINE,
                String.format("  %-14s | %-30s | %-20s | %s",
                        "ISBN", "Title", "Author", "Borrows"),
                THIN,
                rows.isEmpty() ? "  No loan data." : rows,
                LINE
        );
    }

    public String loanActivityByYearReport(Collection<Loan> loans) {
        String rows = loans.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getLoanDate().getYear(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    String bar = "#".repeat((int) Math.min(e.getValue(), 50));
                    return String.format("  %d | %5d | %s", e.getKey(), e.getValue(), bar);
                })
                .collect(Collectors.joining("\n"));

        return String.join("\n",
                LINE,
                "  LOAN ACTIVITY BY YEAR",
                LINE,
                String.format("  %-4s | %-5s | %s", "Year", "Count", "Chart"),
                THIN,
                rows.isEmpty() ? "  No loan data." : rows,
                LINE
        );
    }

    public String membershipTypeDistributionReport(Collection<Member> members) {
        Map<MembershipType, Long> dist = members.stream()
                .collect(Collectors.groupingBy(
                        Member::getMembershipType,
                        Collectors.counting()
                ));

        long total = members.size();

        String rows = Arrays.stream(MembershipType.values())
                .map(type -> {
                    long count = dist.getOrDefault(type, 0L);
                    double pct = total == 0 ? 0.0 : (count * 100.0 / total);
                    return String.format("  %-10s | %5d | %5.1f%%",
                            type.name(), count, pct);
                })
                .collect(Collectors.joining("\n"));

        return String.join("\n",
                LINE,
                "  MEMBERSHIP TYPE DISTRIBUTION",
                LINE,
                String.format("  %-10s | %5s | %s", "Type", "Count", "Share"),
                THIN,
                rows,
                THIN,
                String.format("  Total members: %d", total),
                LINE
        );
    }

    public String genrePopularityReport(Collection<Loan> loans) {
        String rows = loans.stream()
                .collect(Collectors.groupingBy(
                        l -> l.getBook().getGenre(),
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> String.format("  %-20s | %5d loans", e.getKey(), e.getValue()))
                .collect(Collectors.joining("\n"));

        return String.join("\n",
                LINE,
                "  GENRE POPULARITY REPORT",
                LINE,
                String.format("  %-20s | %s", "Genre", "Total Loans"),
                THIN,
                rows.isEmpty() ? "  No loan data." : rows,
                LINE
        );
    }

    public String neverLoanedBooksReport(Collection<Book> books,
                                         Collection<Loan> loans) {
        Set<String> loanedIsbns = loans.stream()
                .map(l -> l.getBook().getIsbn())
                .collect(Collectors.toSet());

        String rows = books.stream()
                .filter(b -> !loanedIsbns.contains(b.getIsbn()))
                .sorted(Comparator.comparing(Book::getTitle,
                        String.CASE_INSENSITIVE_ORDER))
                .map(b -> String.format("  %-14s | %-30s | %-20s | %s",
                        b.getIsbn(),
                        truncate(b.getTitle(), 30),
                        truncate(b.getAuthor(), 20),
                        b.getGenre()))
                .collect(Collectors.joining("\n"));

        long count = books.stream()
                .filter(b -> !loanedIsbns.contains(b.getIsbn()))
                .count();

        return String.join("\n",
                LINE,
                "  NEVER-LOANED BOOKS REPORT",
                LINE,
                String.format("  %-14s | %-30s | %-20s | %s",
                        "ISBN", "Title", "Author", "Genre"),
                THIN,
                rows.isEmpty() ? "  All books have been borrowed at least once." : rows,
                THIN,
                String.format("  Total never loaned: %d", count),
                LINE
        );
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
