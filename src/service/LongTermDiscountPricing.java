package service;

import model.Vehicle;

import java.time.LocalDate;

/** Скидка за длительную аренду: от 7 дней -10%, от 30 дней -20%. */
public class LongTermDiscountPricing implements PricingStrategy {

    @Override
    public double calculatePrice(Vehicle vehicle, LocalDate start, int days) {
        double total = vehicle.getDailyPrice() * days;
        if (days >= 30) return total * 0.80;
        if (days >= 7) return total * 0.90;
        return total;
    }

    @Override
    public String getName() { return "Скидка за долгий срок (7+ дней -10%, 30+ дней -20%)"; }
}
