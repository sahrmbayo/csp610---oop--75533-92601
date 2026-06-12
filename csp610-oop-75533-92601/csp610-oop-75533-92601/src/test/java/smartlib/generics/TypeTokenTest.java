package smartlib.generics;

import org.junit.jupiter.api.Test;
import smartlib.domain.Book;
import smartlib.domain.Repository;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import static org.junit.jupiter.api.Assertions.*;

class TypeTokenTest {

    @Test
    void shouldInspectGenericRepositoryTypeAtRuntime() {
        TypeToken<Repository<Book, String>> token =
                new TypeToken<Repository<Book, String>>() {};

        Type type = token.getType();

        assertTrue(type instanceof ParameterizedType);

        ParameterizedType parameterizedType = (ParameterizedType) type;

        assertEquals(Repository.class, parameterizedType.getRawType());

        Type[] typeArguments = parameterizedType.getActualTypeArguments();

        assertEquals(Book.class, typeArguments[0]);
        assertEquals(String.class, typeArguments[1]);
    }
}