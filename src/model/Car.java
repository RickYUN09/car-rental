package model;

/** Уровень 2 иерархии: Vehicle -> Car. */
public class Car extends Vehicle {

    private int seats;

    public Car(String id, String brand, String model, int year, String plate, double dailyRate, int seats) {
        super(id, brand, model, year, plate, dailyRate); // цепочка конструкторов
        setSeats(seats);
    }

    public int getSeats() { return seats; }

    public void setSeats(int seats) {
        if (seats < 2 || seats > 9) throw new IllegalArgumentException("Мест должно быть от 2 до 9");
        this.seats = seats;
    }

    @Override
    public double getTypeMultiplier() { return 1.0; }

    @Override
    public VehicleType getType() { return VehicleType.CAR; }

    @Override
    public String getExtraData() { return String.valueOf(seats); }

    @Override
    public String describe() {
        return super.describe() + ", мест: " + seats;
    }
}
