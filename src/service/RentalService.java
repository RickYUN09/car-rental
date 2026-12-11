package service;

import exception.EntityNotFoundException;
import exception.InvalidRentalPeriodException;
import exception.VehicleNotAvailableException;
import model.Customer;
import model.Identifiable;
import model.Rental;
import model.Vehicle;
import model.VehicleType;
import repository.Repository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Вся бизнес-логика: аренда, возврат, поиск, отчёты. Меню (ui) только вызывает эти методы. */
public class RentalService {

    private static final int MAX_DAYS = 90;
    private static final double LATE_FEE_MULTIPLIER = 1.5;

    private final Repository<Vehicle> vehicles;
    private final Repository<Customer> customers;
    private final Repository<Rental> rentals;
    private PricingStrategy pricing;

    public RentalService(Repository<Vehicle> vehicles, Repository<Customer> customers,
                         Repository<Rental> rentals, PricingStrategy pricing) {
        this.vehicles = vehicles;
        this.customers = customers;
        this.rentals = rentals;
        this.pricing = pricing;
    }

    // ---------- добавление ----------

    public void addVehicle(Vehicle vehicle) {
        boolean plateTaken = !vehicles.find(v -> v.getPlate().equalsIgnoreCase(vehicle.getPlate())).isEmpty();
        if (plateTaken) throw new IllegalArgumentException("Авто с номером " + vehicle.getPlate() + " уже есть");
        vehicles.add(vehicle);
    }

    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public String newVehicleId() { return nextId("V", vehicles.findAll()); }
    public String newCustomerId() { return nextId("C", customers.findAll()); }

    private static String nextId(String prefix, List<? extends Identifiable> items) {
        int max = items.stream()
                .map(Identifiable::getId)
                .filter(id -> id.startsWith(prefix))
                .mapToInt(id -> parseNumber(id.substring(prefix.length())))
                .max().orElse(0);
        return prefix + (max + 1);
    }

    private static int parseNumber(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0; // нестандартный id просто не учитываем при подсчёте следующего номера
        }
    }

    // ---------- аренда и возврат ----------

    public Rental rentVehicle(String customerId, String vehicleId, int days)
            throws EntityNotFoundException, VehicleNotAvailableException, InvalidRentalPeriodException {
        return rentVehicle(customerId, vehicleId, LocalDate.now(), days);
    }

    /** Версия с датой начала: нужна для демо-данных и тестов (аренда "в прошлом"). */
    public Rental rentVehicle(String customerId, String vehicleId, LocalDate start, int days)
            throws EntityNotFoundException, VehicleNotAvailableException, InvalidRentalPeriodException {
        if (days < 1 || days > MAX_DAYS)
            throw new InvalidRentalPeriodException("Срок аренды должен быть от 1 до " + MAX_DAYS + " дней");

        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Клиент " + customerId + " не найден"));
        Vehicle vehicle = vehicles.findById(vehicleId)
                .orElseThrow(() -> new EntityNotFoundException("Авто " + vehicleId + " не найдено"));
        if (!vehicle.isAvailable())
            throw new VehicleNotAvailableException("Авто " + vehicle.getPlate() + " сейчас в аренде");

        Rental rental = new Rental(nextId("R", rentals.findAll()), vehicle, customer, start, start.plusDays(days));
        rental.setTotalCost(pricing.calculatePrice(vehicle, start, days));
        vehicle.setAvailable(false);
        rentals.add(rental);
        return rental;
    }

    public double returnVehicle(String rentalId)
            throws EntityNotFoundException, InvalidRentalPeriodException {
        return returnVehicle(rentalId, LocalDate.now());
    }

    /** Возврат: при просрочке штраф = дни просрочки × цена за день × 1.5. Возвращает итоговую стоимость. */
    public double returnVehicle(String rentalId, LocalDate returnDate)
            throws EntityNotFoundException, InvalidRentalPeriodException {
        Rental rental = rentals.findById(rentalId)
                .orElseThrow(() -> new EntityNotFoundException("Аренда " + rentalId + " не найдена"));
        if (rental.isReturned())
            throw new InvalidRentalPeriodException("Аренда " + rentalId + " уже закрыта");
        if (returnDate.isBefore(rental.getStartDate()))
            throw new InvalidRentalPeriodException("Дата возврата раньше начала аренды");

        rental.setReturnDate(returnDate);
        double penalty = rental.getLateDays() * rental.getVehicle().getDailyPrice() * LATE_FEE_MULTIPLIER;
        rental.setTotalCost(rental.getTotalCost() + penalty);
        rental.getVehicle().setAvailable(true);
        return rental.getTotalCost();
    }

    // ---------- поиск и списки (Stream API) ----------

    public List<Vehicle> findAvailable(VehicleType type) {
        return vehicles.findAll().stream()
                .filter(v -> v.isAvailable() && (type == null || v.getType() == type))
                .sorted() // естественный порядок: Comparable (по цене)
                .collect(Collectors.toList());
    }

    public List<Vehicle> searchByBrand(String text) {
        String query = text.toLowerCase();
        return vehicles.findAll().stream()
                .filter(v -> v.getBrand().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    public List<Vehicle> getVehiclesSorted(Comparator<Vehicle> comparator) {
        return vehicles.findAll().stream().sorted(comparator).collect(Collectors.toList());
    }

    public List<Rental> getActiveRentals() {
        return rentals.find(r -> !r.isReturned());
    }

    // ---------- отчёты (Stream API) ----------

    public Map<VehicleType, Double> revenueByType() {
        return rentals.findAll().stream().collect(Collectors.groupingBy(
                r -> r.getVehicle().getType(),
                () -> new EnumMap<VehicleType, Double>(VehicleType.class),
                Collectors.summingDouble(Rental::getTotalCost)));
    }

    public List<Map.Entry<Vehicle, Long>> topRentedVehicles(int n) {
        Map<Vehicle, Long> counts = rentals.findAll().stream()
                .collect(Collectors.groupingBy(Rental::getVehicle, Collectors.counting()));
        return counts.entrySet().stream()
                .sorted(Map.Entry.<Vehicle, Long>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    public List<Rental> overdueRentals() {
        return rentals.findAll().stream()
                .filter(r -> !r.isReturned() && r.isOverdue())
                .collect(Collectors.toList());
    }

    /** Set убирает дубликаты: работает благодаря equals/hashCode в Customer. */
    public Set<Customer> uniqueRenters() {
        return rentals.findAll().stream().map(Rental::getCustomer).collect(Collectors.toSet());
    }

    public double totalRevenue() {
        return rentals.findAll().stream().mapToDouble(Rental::getTotalCost).sum();
    }

    // ---------- доступ к данным ----------

    public List<Vehicle> getAllVehicles() { return vehicles.findAll(); }
    public List<Customer> getAllCustomers() { return customers.findAll(); }
    public List<Rental> getAllRentals() { return rentals.findAll(); }
    public boolean isEmpty() { return vehicles.findAll().isEmpty() && customers.findAll().isEmpty(); }

    public PricingStrategy getPricing() { return pricing; }
    public void setPricing(PricingStrategy pricing) { this.pricing = pricing; }
}
