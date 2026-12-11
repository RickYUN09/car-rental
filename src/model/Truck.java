package model;

/** Уровень 2 иерархии: Vehicle -> Truck. */
public class Truck extends Vehicle {

    private double loadCapacityKg;

    public Truck(String id, String brand, String model, int year, String plate,
                 double dailyRate, double loadCapacityKg) {
        super(id, brand, model, year, plate, dailyRate);
        setLoadCapacityKg(loadCapacityKg);
    }

    public double getLoadCapacityKg() { return loadCapacityKg; }

    public void setLoadCapacityKg(double loadCapacityKg) {
        if (loadCapacityKg <= 0) throw new IllegalArgumentException("Грузоподъёмность должна быть больше 0");
        this.loadCapacityKg = loadCapacityKg;
    }

    @Override
    public double getTypeMultiplier() { return 1.5; }

    @Override
    public VehicleType getType() { return VehicleType.TRUCK; }

    @Override
    public String getExtraData() { return String.valueOf(loadCapacityKg); }

    @Override
    public String describe() {
        return super.describe() + ", грузоподъёмность: " + loadCapacityKg + " кг";
    }
}
