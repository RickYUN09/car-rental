package repository;

import model.Identifiable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Хранилище в памяти. Map по id даёт быстрый поиск, LinkedHashMap сохраняет порядок добавления. */
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {

    private final Map<String, T> items = new LinkedHashMap<>();

    @Override
    public void add(T item) {
        if (item == null) throw new IllegalArgumentException("Объект не может быть null");
        if (items.containsKey(item.getId()))
            throw new IllegalArgumentException("Элемент с id " + item.getId() + " уже существует");
        items.put(item.getId(), item);
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values()); // копия: снаружи нельзя испортить внутренний Map
    }

    @Override
    public List<T> find(Predicate<T> filter) {
        return items.values().stream().filter(filter).collect(Collectors.toList());
    }

    @Override
    public boolean remove(String id) {
        return items.remove(id) != null;
    }
}
