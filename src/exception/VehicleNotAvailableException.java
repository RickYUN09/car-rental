package exception;

/** Авто занято или недоступно. Проверяемое исключение (extends Exception): вызывающий код обязан его обработать. */
public class VehicleNotAvailableException extends Exception {
    public VehicleNotAvailableException(String message) {
        super(message);
    }
}
