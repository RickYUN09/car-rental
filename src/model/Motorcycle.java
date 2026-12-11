package model;

/** Уровень 2 иерархии: Vehicle -> Motorcycle. */
public class Motorcycle extends Vehicle {

    private int engineCc;

    public Motorcycle(String id, String brand, String model, int year, String plate,
                      double dailyRate, int engineCc) {
        super(id, brand, model, year, plate, dailyRate);
        setEngineCc(engineCc);
    }

    public int getEngineCc() { return engineCc; }

    public void setEngineCc(int engineCc) {
        if (engineCc < 50) throw new IllegalArgumentException("Объём двигателя слишком мал");
        this.engineCc = engineCc;
    }

    @Override
    public double getTypeMultiplier() { return 0.7; }

    @Override
    public VehicleType getType() { return VehicleType.MOTORCYCLE; }

    @Override
    public String getExtraData() { return String.valueOf(engineCc); }

    @Override
    public String describe() {
        return super.describe() + ", двигатель: " + engineCc + " см3";
    }
}
