package smartlib.generics;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface Repository<T, ID extends Comparable<ID>> {

    void save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    List<T> findBy(Predicate<T> predicate);
    boolean deleteById(ID id);
    int count();
    void saveAll(Collection<? extends T> entities);
}
