package model;

/** Уровень 3 иерархии: Vehicle -> Car -> LuxuryCar. */
public class LuxuryCar extends Car {

    private boolean withDriver;

    public LuxuryCar(String id, String brand, String model, int year, String plate,
                     double dailyRate, int seats, boolean withDriver) {
        super(id, brand, model, year, plate, dailyRate, seats);
        this.withDriver = withDriver;
    }

    public boolean isWithDriver() { return withDriver; }
    public void setWithDriver(boolean withDriver) { this.withDriver = withDriver; }

    // Переопределяем множитель Car (1.0): люкс дороже вдвое, с водителем ещё +50%
    @Override
    public double getTypeMultiplier() {
        double base = super.getTypeMultiplier() * 2.0;
        return withDriver ? base * 1.5 : base;
    }

    @Override
    public VehicleType getType() { return VehicleType.LUXURY; }

    @Override
    public String getExtraData() { return super.getExtraData() + "|" + withDriver; }

    @Override
    public String describe() {
        return super.describe() + (withDriver ? ", с водителем" : ", без водителя");
    }
}
