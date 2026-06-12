package smartlib.functional;

import smartlib.domain.Book;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.domain.MembershipType;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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

    public List<Book> topBorrowedBooks(int n) {
        return loans.stream()
                .collect(Collectors.groupingBy(
                        Loan::book,
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<Book, Long>comparingByValue().reversed())
                .limit(n)
                .map(Map.Entry::getKey)
                .toList();
    }

    public List<Member> overdueMembers() {
        LocalDate today = LocalDate.now();

        return loans.stream()
                .filter(loan -> loan.isOverdue(today))
                .map(Loan::member)
                .distinct()
                .toList();
    }

    public Map<MembershipType, Double> avgFineByMembership() {
        return members.stream()
                .collect(Collectors.groupingBy(
                        Member::membershipType,
                        Collectors.averagingDouble(Member::outstandingFine)
                ));
    }

    public List<String> sortedAuthors() {
        return books.stream()
                .map(Book::author)
                .distinct()
                .sorted()
                .toList();
    }

    public Map<Boolean, List<Book>> partitionByAvailability() {
        return books.stream()
                .collect(Collectors.partitioningBy(Book::isAvailable));
    }

    public Optional<String> isbnListForAuthor(String author) {
        String result = books.stream()
                .filter(book -> book.author().equalsIgnoreCase(author))
                .map(Book::isbn)
                .collect(Collectors.joining(", "));

        return result.isBlank() ? Optional.empty() : Optional.of(result);
    }

    public Map<Integer, Long> loansPerMonth(int year) {
        return loans.stream()
                .filter(loan -> loan.loanDate().getYear() == year)
                .collect(Collectors.groupingBy(
                        loan -> loan.loanDate().getMonthValue(),
                        java.util.TreeMap::new,
                        Collectors.counting()
                ));
    }
}