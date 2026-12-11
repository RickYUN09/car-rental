package service;

import model.Vehicle;

import java.time.LocalDate;

/** Паттерн Strategy: способ расчёта цены можно менять, не трогая RentalService. */
public interface PricingStrategy {
    double calculatePrice(Vehicle vehicle, LocalDate start, int days);
    String getName();
}
