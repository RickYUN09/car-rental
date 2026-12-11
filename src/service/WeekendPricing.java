package service;

import model.Vehicle;

import java.time.DayOfWeek;
import java.time.LocalDate;

/** Выходной тариф: суббота и воскресенье дороже на 25%. */
public class WeekendPricing implements PricingStrategy {

    @Override
    public double calculatePrice(Vehicle vehicle, LocalDate start, int days) {
        double total = 0;
        for (int i = 0; i < days; i++) {
            DayOfWeek day = start.plusDays(i).getDayOfWeek();
            boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
            total += vehicle.getDailyPrice() * (weekend ? 1.25 : 1.0);
        }
        return total;
    }

    @Override
    public String getName() { return "Выходной (сб и вс +25%)"; }
}
