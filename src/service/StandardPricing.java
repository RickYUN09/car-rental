package service;

import model.Vehicle;

import java.time.LocalDate;

/** Обычный тариф: цена за день × число дней. */
public class StandardPricing implements PricingStrategy {

    @Override
    public double calculatePrice(Vehicle vehicle, LocalDate start, int days) {
        return vehicle.getDailyPrice() * days;
    }

    @Override
    public String getName() { return "Стандартный"; }
}
