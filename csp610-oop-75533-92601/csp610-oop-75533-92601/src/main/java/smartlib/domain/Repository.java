package smartlib.domain;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction for saving, finding, listing, and deleting entities.
 *
 * @param <T>  the entity type
 * @param <ID> the ID type
 */
public interface Repository<T, ID> {
    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void delete(ID id);
}