package smartlib.patterns.creational;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class LoanMetadata {

    public record Meta(
            String notes,
            int    renewalCount,
            String referenceCode
    ) {}

    private static final Map<String, Meta> STORE = new ConcurrentHashMap<>();

    private LoanMetadata() { /* utility class */ }

    public static void attach(String loanId,
                              String notes,
                              int    renewalCount,
                              String referenceCode) {
        STORE.put(loanId, new Meta(notes, renewalCount, referenceCode));
    }

    public static Optional<Meta> get(String loanId) {
        return Optional.ofNullable(STORE.get(loanId));
    }
    public static Map<String, Meta> all() {
        return Collections.unmodifiableMap(STORE);
    }

    public static void clear() { STORE.clear(); }
}
