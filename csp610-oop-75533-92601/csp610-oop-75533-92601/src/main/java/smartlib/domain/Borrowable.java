package smartlib.domain;

/**
 * Represents any item that can be borrowed from the library.
 */
public interface Borrowable {
    String getId();

    String getTitle();

    boolean isAvailable();

    int getAvailableCopies();
}