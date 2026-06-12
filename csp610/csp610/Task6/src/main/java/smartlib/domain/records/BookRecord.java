package smartlib.domain.records;

import smartlib.domain.Genre;

import java.util.Objects;

public record BookRecord(
        String isbn,
        String title,
        String author,
        Genre genre,
        int yearPublished,
        int totalCopies,
        int availableCopies
) {
    public BookRecord {
        Objects.requireNonNull(isbn, "ISBN must not be null");
        Objects.requireNonNull(title, "Title must not be null");
        Objects.requireNonNull(author, "Author must not be null");
        Objects.requireNonNull(genre, "Genre must not be null");
        if (yearPublished < 0) throw new IllegalArgumentException("Year must be non-negative");
        if (totalCopies < 0) throw new IllegalArgumentException("Total copies must be non-negative");
        if (availableCopies < 0 || availableCopies > totalCopies)
            throw new IllegalArgumentException("Available copies must be between 0 and totalCopies");
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public BookRecord withAvailableCopies(int newAvailable) {
        return new BookRecord(isbn, title, author, genre, yearPublished, totalCopies, newAvailable);
    }

    public BookRecord decrementAvailable() {
        if (availableCopies == 0) throw new IllegalStateException("No copies available to borrow");
        return withAvailableCopies(availableCopies - 1);
    }

    public BookRecord incrementAvailable() {
        if (availableCopies >= totalCopies) throw new IllegalStateException("All copies already returned");
        return withAvailableCopies(availableCopies + 1);
    }
}
