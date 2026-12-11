package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Одна аренда: клиент берёт машину на период. Связь с Vehicle и Customer: ассоциация. */
public class Rental implements Identifiable {

    private final String id;
    private final Vehicle vehicle;
    private final Customer customer;
    private final LocalDate startDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;   // null, пока машина не возвращена
    private double totalCost;

    public Rental(String id, Vehicle vehicle, Customer customer, LocalDate startDate, LocalDate dueDate) {
        if (vehicle == null || customer == null) throw new IllegalArgumentException("Нужны авто и клиент");
        if (startDate == null || dueDate == null || !dueDate.isAfter(startDate))
            throw new IllegalArgumentException("Дата возврата должна быть позже даты начала");
        this.id = id;
        this.vehicle = vehicle;
        this.customer = customer;
        this.startDate = startDate;
        this.dueDate = dueDate;
    }

    /** Количество дней аренды по плану. */
    public int getPlannedDays() {
        return (int) ChronoUnit.DAYS.between(startDate, dueDate);
    }

    public boolean isReturned() { return returnDate != null; }

    /** Просрочена, если не возвращена и срок прошёл (или вернули после срока). */
    public boolean isOverdue() {
        LocalDate end = isReturned() ? returnDate : LocalDate.now();
        return end.isAfter(dueDate);
    }

    /** Дней просрочки (0, если вовремя). */
    public long getLateDays() {
        LocalDate end = isReturned() ? returnDate : LocalDate.now();
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    @Override
    public String getId() { return id; }

    public Vehicle getVehicle() { return vehicle; }
    public Customer getCustomer() { return customer; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getTotalCost() { return totalCost; }

    public void setReturnDate(LocalDate returnDate) {
        if (returnDate != null && returnDate.isBefore(startDate))
            throw new IllegalArgumentException("Возврат раньше начала аренды");
        this.returnDate = returnDate;
    }

    public void setTotalCost(double totalCost) {
        if (totalCost < 0) throw new IllegalArgumentException("Стоимость не может быть отрицательной");
        this.totalCost = totalCost;
    }

    @Override
    public String toString() {
        return String.format("Аренда %s: %s -> %s, %s - %s%s",
                id, vehicle.getPlate(), customer.getName(), startDate, dueDate,
                isReturned() ? " (возвращена " + returnDate + ")" : "");
    }
}
