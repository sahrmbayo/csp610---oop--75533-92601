package smartlib.domain;


import java.util.Objects;

public class Book implements Borrowable {
    private final String isbn;
    private final String title;
    private final String author;
    private final String genre;
    private final int yearPublished;
    private final int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author,
                String genre, int yearPublished, int totalCopies) {
        this.isbn = Objects.requireNonNull(isbn, "ISBN must not be null");
        this.title = Objects.requireNonNull(title, "Title must not be null");
        this.author = Objects.requireNonNull(author, "Author must not be null");
        this.genre = genre;
        this.yearPublished = yearPublished;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    @Override
    public String getId() { return isbn; }

    @Override
    public String getTitle() { return title; }

    @Override
    public boolean isAvailable() { return availableCopies > 0; }

    @Override
    public int getAvailableCopies() { return availableCopies; }

    public String getIsbn() { return isbn; }
    public String getAuthor() { return author; }
    public String getGenre() { return genre; }
    public int getYearPublished() { return yearPublished; }
    public int getTotalCopies() { return totalCopies; }

    public void decrementCopies() {
        if (availableCopies <= 0)
            throw new IllegalStateException("No available copies for: " + title);
        availableCopies--;
    }

    public void incrementCopies() {
        if (availableCopies >= totalCopies)
            throw new IllegalStateException("All copies already returned for: " + title);
        availableCopies++;
    }

    @Override
    public String toString() {
        return String.format("Book[isbn=%s, title=%s, author=%s, available=%d/%d]",
                isbn, title, author, availableCopies, totalCopies);
    }
}