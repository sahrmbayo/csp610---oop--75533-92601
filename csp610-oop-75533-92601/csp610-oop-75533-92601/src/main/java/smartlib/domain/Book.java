package smartlib.domain;

import java.util.Objects;

public class Book implements Borrowable, Comparable<Book> {

    private final String isbn;
    private final String title;
    private final String author;
    private final String genre;
    private final int yearPublished;
    private final int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, String genre,
                int yearPublished, int totalCopies, int availableCopies) {

        if (totalCopies < 0) {
            throw new IllegalArgumentException("Total copies cannot be negative");
        }

        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new IllegalArgumentException("Available copies must be between 0 and total copies");
        }

        this.isbn = Objects.requireNonNull(isbn);
        this.title = Objects.requireNonNull(title);
        this.author = Objects.requireNonNull(author);
        this.genre = Objects.requireNonNull(genre);
        this.yearPublished = yearPublished;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String isbn() {
        return isbn;
    }

    public String title() {
        return title;
    }

    public String author() {
        return author;
    }

    public String genre() {
        return genre;
    }

    public int yearPublished() {
        return yearPublished;
    }

    public int totalCopies() {
        return totalCopies;
    }

    public void borrowCopy() {
        if (availableCopies <= 0) {
            throw new IllegalStateException("No available copies");
        }
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies are already available");
        }
        availableCopies++;
    }

    @Override
    public String getId() {
        return isbn;
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public boolean isAvailable() {
        return availableCopies > 0;
    }

    @Override
    public int getAvailableCopies() {
        return availableCopies;
    }

    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }
}