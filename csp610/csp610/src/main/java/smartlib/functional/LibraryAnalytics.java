package smartlib.functional;

import java.util.*;
import java.util.stream.*;
import java.time.LocalDate;
import smartlib.domain.*;

public class LibraryAnalytics {

    private final List<Loan> loans;
    private final List<Member> members;
    private final List<Book> books;

    public LibraryAnalytics(List<Loan> loans,
                            List<Member> members,
                            List<Book> books) {
        this.loans = List.copyOf(loans);
        this.members = List.copyOf(members);
        this.books = List.copyOf(books);
    }

    /** 4.1a: Top N most-borrowed books, most borrowed first. */
    public List<Book> topBorrowedBooks(int n) {
        return loans.stream()
                .collect(Collectors.groupingBy(Loan::getBook, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Book, Long>comparingByValue().reversed())
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /** 4.1b: Members with overdue loans as of today. */
    public List<Member> overdueMembers() {
        LocalDate today = LocalDate.now();
        return loans.stream()
                .filter(loan -> !loan.isOverdue() == false) // or loan.isOverdue()
                .map(Loan::getMember)
                .distinct()
                .collect(Collectors.toList());
    }

    /** 4.1c: Average fine per membership type. */
    public Map<MembershipType, Double> avgFineByMembership() {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        loan -> loan.getMember().getMembershipType(),
                        Collectors.averagingDouble(loan -> {
                            long daysOverdue = loan.getDaysOverdue();
                            return daysOverdue * 0.5; // Assuming fine is $0.5 per day
                        })));
    }

    /** 4.1d: All unique authors in the catalogue, sorted alphabetically. */
    public List<String> sortedAuthors() {
        return books.stream()
                .map(Book::getAuthor)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    /** 4.1e: Partition books into available and unavailable. */
    public Map<Boolean, List<Book>> partitionByAvailability() {
        return books.stream()
                .collect(Collectors.partitioningBy(Borrowable::isAvailable));
    }

    /** 4.1f: Build a comma-separated ISBN list for a given author. */
    public Optional<String> isbnListForAuthor(String author) {
        return books.stream()
                .filter(book -> book.getAuthor().equalsIgnoreCase(author))
                .map(Book::getIsbn)
                .collect(Collectors.collectingAndThen(
                        Collectors.joining(","),
                        s -> s.isEmpty() ? Optional.empty() : Optional.of(s)));
    }

    /** 4.1g: Loan count per month for a given year (sorted by month). */
    public Map<Integer, Long> loansPerMonth(int year) {
        return loans.stream()
                .filter(loan -> loan.getLoanDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        loan -> loan.getLoanDate().getMonthValue(),
                        TreeMap::new,
                        Collectors.counting()));
    }
}