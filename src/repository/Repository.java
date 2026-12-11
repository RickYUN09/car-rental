package repository;

import model.Identifiable;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Обобщённый (generic) интерфейс хранилища.
 * T может быть любым типом, у которого есть id (T extends Identifiable).
 */
public interface Repository<T extends Identifiable> {
    void add(T item);
    Optional<T> findById(String id);
    List<T> findAll();
    List<T> find(Predicate<T> filter);
    boolean remove(String id);
}
