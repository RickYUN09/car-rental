package model;

/**
 * Абстрактный базовый класс (уровень 1 иерархии).
 * Нельзя создать new Vehicle(): только наследников.
 * Реализует три интерфейса: Identifiable, Rentable, Comparable.
 */
public abstract class Vehicle implements Identifiable, Rentable, Comparable<Vehicle> {

    // Инкапсуляция: все поля private
    private final String id;      // final: id не меняется после создания
    private String brand;
    private String model;
    private int year;
    private final String plate;
    private double dailyRate;
    private boolean available = true;

    protected Vehicle(String id, String brand, String model, int year, String plate, double dailyRate) {
        // Валидация в конструкторе: через сеттеры, чтобы правила были в одном месте
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Id не может быть пустым");
        if (plate == null || plate.isBlank()) throw new IllegalArgumentException("Номер не может быть пустым");
        this.id = id;
        this.plate = plate;
        setBrand(brand);
        setModel(model);
        setYear(year);
        setDailyRate(dailyRate);
    }

    // Абстрактные методы: каждый наследник обязан реализовать по-своему
    public abstract double getTypeMultiplier();
    public abstract VehicleType getType();

    /** Доп. данные типа в виде строки: нужны для сохранения в файл (у каждого типа свои). */
    public abstract String getExtraData();

    /** Цена за день с учётом типа. Вызывается полиморфно через ссылку Vehicle. */
    public double getDailyPrice() {
        return dailyRate * getTypeMultiplier();
    }

    /** Описание. Наследники переопределяют и дополняют через super.describe(). */
    public String describe() {
        return String.format("%s %s (%d), номер %s, %.2f/день",
                brand, model, year, plate, getDailyPrice());
    }

    // Естественный порядок сортировки: по цене за день (Comparable)
    @Override
    public int compareTo(Vehicle other) {
        return Double.compare(this.getDailyPrice(), other.getDailyPrice());
    }

    @Override
    public String getId() { return id; }

    @Override
    public boolean isAvailable() { return available; }

    @Override
    public void setAvailable(boolean available) { this.available = available; }

    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public String getPlate() { return plate; }
    public double getDailyRate() { return dailyRate; }

    // Сеттеры с валидацией (только там, где поле реально меняется)
    public void setBrand(String brand) {
        if (brand == null || brand.isBlank()) throw new IllegalArgumentException("Марка не может быть пустой");
        this.brand = brand;
    }

    public void setModel(String model) {
        if (model == null || model.isBlank()) throw new IllegalArgumentException("Модель не может быть пустой");
        this.model = model;
    }

    public void setYear(int year) {
        if (year < 1990 || year > java.time.Year.now().getValue() + 1)
            throw new IllegalArgumentException("Некорректный год: " + year);
        this.year = year;
    }

    public void setDailyRate(double dailyRate) {
        if (dailyRate <= 0) throw new IllegalArgumentException("Цена должна быть больше 0");
        this.dailyRate = dailyRate;
    }

    @Override
    public String toString() { return describe(); }
}
