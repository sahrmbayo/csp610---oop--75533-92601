package smartlib.patterns.behavioural;

/**
 * Observer contract.
 * Functional interface so it can also be used with lambdas.
 */
@FunctionalInterface
public interface LibraryEventListener {
    void onEvent(LibraryEvent event);
}
