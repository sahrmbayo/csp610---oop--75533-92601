package smartlib.generics;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/**
 * Captures generic type information using anonymous subclassing.
 *
 * Example:
 * TypeToken<Repository<Book, String>> token =
 *      new TypeToken<Repository<Book, String>>() {};
 */
public abstract class TypeToken<T> {

    private final Type type;

    protected TypeToken() {
        Type superClass = getClass().getGenericSuperclass();

        if (superClass instanceof ParameterizedType parameterizedType) {
            this.type = parameterizedType.getActualTypeArguments()[0];
        } else {
            throw new IllegalStateException("TypeToken must be created with generic type information.");
        }
    }

    public Type getType() {
        return type;
    }
}