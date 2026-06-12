package smartlib.domain;

public interface Borrowable {
    String getId();
    String getTitle();
    boolean isAvailable();
    int getAvailableCopies();
}