package exception;

/** Объект не найден. Проверяемое исключение (extends Exception): вызывающий код обязан его обработать. */
public class EntityNotFoundException extends Exception {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
