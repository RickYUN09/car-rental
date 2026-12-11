package model;

/** Роль "можно арендовать". Сервис работает с этим интерфейсом, а не с конкретными классами. */
public interface Rentable {
    boolean isAvailable();
    void setAvailable(boolean available);
}
