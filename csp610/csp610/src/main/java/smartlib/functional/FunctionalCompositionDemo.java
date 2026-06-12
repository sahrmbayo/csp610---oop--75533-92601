package smartlib.functional;

import java.util.*;
import java.util.function.*;
import java.time.LocalDate;
import smartlib.domain.*;
import java.util.regex.Pattern;

/**
 * Demonstrates method references and functional composition as required in 4.3
 */
public class FunctionalCompositionDemo {

    // Sample data for demonstration
    private final List<Book> books;
    private final List<Member> members;

    public FunctionalCompositionDemo(List<Book> books, List<Member> members) {
        this.books = books;
        this.members = members;
    }

    /**
     * 4.3a: Rewriting the four kinds of method reference applied to SmartLib operations
     */
    public void demonstrateMethodReferences() {
        // 1. Static method reference: String::valueOf
        List<String> bookIdsAsStrings = books.stream()
                .map(Book::getIsbn)
                .map(String::valueOf) // static method reference
                .toList();

        // 2. Instance method reference (unbound): String::toUpperCase
        List<String> upperCaseTitles = books.stream()
                .map(Book::getTitle)
                .map(String::toUpperCase) // unbound instance method reference
                .toList();

        // 3. Instance method reference (bound): member.getName()::toString (actually, we capture the instance)
        // For bound reference, we need a specific instance
        if (!members.isEmpty()) {
            Member firstMember = members.get(0);
            Supplier<String> nameSupplier = firstMember::getName; // bound instance method reference
            String name = nameSupplier.get();
        }

        // 4. Constructor reference: Book::new (requires matching constructor)
        // We would need data to construct books, so this is conceptual
        // Function<String, Book> bookFactory = isbn -> new Book(isbn, "Unknown", "Unknown", "Unknown", 2020, 1);
        // Using constructor reference directly isn't possible without matching constructor signature
    }

    /**
     * 4.3b: Composing two Predicate<Book> instances (available AND published after 2010)
     * using and(), and demonstrating negate() and or().
     */
    public void demonstratePredicateComposition() {
        // Define individual predicates
        Predicate<Book> availableBook = Borrowable::isAvailable;
        Predicate<Book> publishedAfter2010 = book -> book.getYearPublished() > 2010;

        // Combine with AND (available AND published after 2010)
        Predicate<Book> availableAndRecent = availableBook.and(publishedAfter2010);

        // Demonstrate negate(): NOT (available AND published after 2010)
        Predicate<Book> notAvailableOrOld = availableAndRecent.negate();

        // Demonstrate OR: (available OR published after 2010)
        Predicate<Book> availableOrRecent = availableBook.or(publishedAfter2010);

        // Use the composed predicates
        List<Book> availableRecentBooks = books.stream()
                .filter(availableAndRecent)
                .toList();

        List<Book> notAvailableOrOldBooks = books.stream()
                .filter(notAvailableOrOld)
                .toList();

        List<Book> availableOrRecentBooks = books.stream()
                .filter(availableOrRecent)
                .toList();
    }

    /**
     * 4.3c: Implement a pipeline that uses Function.compose and Function.andThen
     * to transform a raw ISBN string into a validated, formatted book identifier.
     */
    public void demonstrateFunctionComposition() {
        // Step 1: Trim whitespace from raw ISBN
        Function<String, String> trimIsbn = String::trim;

        // Step 2: Validate ISBN format (simplified: 10 or 13 digits, possibly with hyphens)
        Function<String, Boolean> validateIsbnFormat = isbn -> {
            String cleaned = isbn.replaceAll("[-\\s]", "");
            return Pattern.matches("\\d{10}", cleaned) || Pattern.matches("\\d{13}", cleaned);
        };

        // Step 3: Format ISBN (remove hyphens and spaces, uppercase if letters present)
        Function<String, String> formatIsbn = isbn -> 
            isbn.replaceAll("[-\\s]", "").toUpperCase();

        // Step 4: Add prefix "ISBN:" to formatted identifier
        Function<String, String> addPrefix = formatted -> "ISBN:" + formatted;

        // Using andThen: trim -> validate -> format -> addPrefix
        // Note: We need to handle the Boolean result from validation, so we'll use a different approach
        
        // Better approach: Create a pipeline that either returns formatted ISBN or throws exception/error
        Function<String, String> processIsbn = trimIsbn
                .andThen(isbn -> {
                    if (!validateIsbnFormat.apply(isbn)) {
                        throw new IllegalArgumentException("Invalid ISBN format: " + isbn);
                    }
                    return isbn;
                })
                .andThen(formatIsbn)
                .andThen(addPrefix);

        // Using compose: reverse order (addPrefix compose formatIsbn compose validateCompose trimIsbn)
        // But we need to handle validation differently for compose example
        
        // For compose demonstration, let's create separate functions without validation in the chain
        Function<String, String> addPrefixCompose = formatted -> "ISBN:" + formatted;
        Function<String, String> formatIsbnCompose = isbn -> isbn.replaceAll("[-\\s]", "").toUpperCase();
        Function<String, String> trimIsbnCompose = String::trim;
        
        // compose is right-to-left: (addPrefixCompose compose formatIsbnCompose compose trimIsbnCompose)(input)
        // equals addPrefixCompose(formatIsbnCompose(trimIsbnCompose(input)))
        Function<String, String> processingPipeline = addPrefixCompose
                .compose(formatIsbnCompose)
                .compose(trimIsbnCompose);
        
        // Example usage:
        String rawIsbn = "  978-0-123456-47-2  ";
        try {
            String processed1 = processIsbn.apply(rawIsbn); // using andThen
            String processed2 = processingPipeline.apply(rawIsbn); // using compose
            // Both should produce "ISBN:9780123456472"
        } catch (IllegalArgumentException e) {
            // Handle invalid ISBN
        }
    }

    // Main method to run demonstrations
    public static void main(String[] args) {
        // Create sample data for demonstration
        List<Book> sampleBooks = Arrays.asList(
                new Book("978-0-123456-47-2", "Effective Java", "Joshua Bloch", "Programming", 2018, 5),
                new Book("978-0-26253305-8", "Introduction to Algorithms", "Thomas H. Cormen", "Computer Science", 2009, 3),
                new Book("1234567890", "Sample Book", "Author Name", "Fiction", 2022, 2)
        );
        
        List<Member> sampleMembers = Arrays.asList(
                new Member("M001", "John Doe", "john@example.com"),
                new Member("M002", "Jane Smith", "jane@example.com")
        );
        // Set membership types (assuming we can set them after construction)
        // In real code, we'd pass them to constructor
        
        FunctionalCompositionDemo demo = new FunctionalCompositionDemo(sampleBooks, sampleMembers);
        demo.demonstrateMethodReferences();
        demo.demonstratePredicateComposition();
        demo.demonstrateFunctionComposition();
        
        System.out.println("Functional composition demonstrations completed.");
    }
}