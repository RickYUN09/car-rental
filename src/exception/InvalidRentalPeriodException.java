package exception;

/** Некорректный срок или состояние аренды. Проверяемое исключение (extends Exception): вызывающий код обязан его обработать. */
public class InvalidRentalPeriodException extends Exception {
    public InvalidRentalPeriodException(String message) {
        super(message);
    }
}
