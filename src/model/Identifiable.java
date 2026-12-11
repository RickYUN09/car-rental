package model;

/** Всё, что хранится в репозитории, должно иметь уникальный id. */
public interface Identifiable {
    String getId();
}
