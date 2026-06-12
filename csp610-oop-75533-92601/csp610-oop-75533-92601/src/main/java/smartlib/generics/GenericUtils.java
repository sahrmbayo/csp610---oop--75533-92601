package smartlib.generics;

import java.util.Optional;

public class GenericUtils {

    private GenericUtils() {
        // Utility class, so no object should be created.
    }

    public static <T> Optional<T> safeCast(Object obj, Class<T> clazz) {
        if (clazz.isInstance(obj)) {
            return Optional.of(clazz.cast(obj));
        }

        return Optional.empty();
    }
}