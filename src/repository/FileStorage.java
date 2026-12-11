package repository;

import model.Car;
import model.Customer;
import model.LuxuryCar;
import model.Motorcycle;
import model.Rental;
import model.Truck;
import model.Vehicle;
import model.VehicleType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Сохранение и загрузка данных в CSV-файлы (разделитель ';') через Path и Files.
 * Если файла нет, возвращается пустой список (первый запуск).
 * Повреждённая строка пропускается с предупреждением, программа не падает.
 */
public class FileStorage {

    private static final String SEP = ";";
    private final Path dir;

    public FileStorage(Path dir) {
        this.dir = dir;
    }

    // ---------- Vehicles ----------

    public void saveVehicles(List<Vehicle> vehicles) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Vehicle v : vehicles) {
            lines.add(String.join(SEP,
                    v.getType().name(), v.getId(), clean(v.getBrand()), clean(v.getModel()),
                    String.valueOf(v.getYear()), clean(v.getPlate()),
                    String.valueOf(v.getDailyRate()), String.valueOf(v.isAvailable()),
                    v.getExtraData())); // у каждого типа своя строка: полиморфизм
        }
        write("vehicles.csv", lines);
    }

    public List<Vehicle> loadVehicles() throws IOException {
        List<Vehicle> result = new ArrayList<>();
        int lineNo = 0;
        for (String line : read("vehicles.csv")) {
            lineNo++;
            try {
                String[] p = line.split(SEP, -1);
                int year = Integer.parseInt(p[4]);
                double rate = Double.parseDouble(p[6]);
                Vehicle v = switch (VehicleType.valueOf(p[0])) {
                    case CAR -> new Car(p[1], p[2], p[3], year, p[5], rate, Integer.parseInt(p[8]));
                    case LUXURY -> {
                        String[] e = p[8].split("\\|");
                        yield new LuxuryCar(p[1], p[2], p[3], year, p[5], rate,
                                Integer.parseInt(e[0]), Boolean.parseBoolean(e[1]));
                    }
                    case TRUCK -> new Truck(p[1], p[2], p[3], year, p[5], rate, Double.parseDouble(p[8]));
                    case MOTORCYCLE -> new Motorcycle(p[1], p[2], p[3], year, p[5], rate, Integer.parseInt(p[8]));
                };
                v.setAvailable(Boolean.parseBoolean(p[7]));
                result.add(v);
            } catch (RuntimeException e) {
                warn("vehicles.csv", lineNo, e);
            }
        }
        return result;
    }

    // ---------- Customers ----------

    public void saveCustomers(List<Customer> customers) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Customer c : customers) {
            lines.add(String.join(SEP, c.getId(), clean(c.getName()), clean(c.getLicenseNumber()), clean(c.getPhone())));
        }
        write("customers.csv", lines);
    }

    public List<Customer> loadCustomers() throws IOException {
        List<Customer> result = new ArrayList<>();
        int lineNo = 0;
        for (String line : read("customers.csv")) {
            lineNo++;
            try {
                String[] p = line.split(SEP, -1);
                result.add(new Customer(p[0], p[1], p[2], p[3]));
            } catch (RuntimeException e) {
                warn("customers.csv", lineNo, e);
            }
        }
        return result;
    }

    // ---------- Rentals ----------

    public void saveRentals(List<Rental> rentals) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Rental r : rentals) {
            lines.add(String.join(SEP,
                    r.getId(), r.getVehicle().getId(), r.getCustomer().getId(),
                    r.getStartDate().toString(), r.getDueDate().toString(),
                    r.getReturnDate() == null ? "" : r.getReturnDate().toString(),
                    String.valueOf(r.getTotalCost())));
        }
        write("rentals.csv", lines);
    }

    /** Аренды хранят только id авто и клиента, поэтому нужны репозитории, чтобы найти сами объекты. */
    public List<Rental> loadRentals(Repository<Vehicle> vehicles, Repository<Customer> customers) throws IOException {
        List<Rental> result = new ArrayList<>();
        int lineNo = 0;
        for (String line : read("rentals.csv")) {
            lineNo++;
            try {
                String[] p = line.split(SEP, -1);
                Optional<Vehicle> v = vehicles.findById(p[1]);
                Optional<Customer> c = customers.findById(p[2]);
                if (v.isEmpty() || c.isEmpty()) {
                    System.err.println("rentals.csv, строка " + lineNo + ": авто или клиент не найден, строка пропущена");
                    continue;
                }
                Rental r = new Rental(p[0], v.get(), c.get(), LocalDate.parse(p[3]), LocalDate.parse(p[4]));
                if (!p[5].isEmpty()) r.setReturnDate(LocalDate.parse(p[5]));
                r.setTotalCost(Double.parseDouble(p[6]));
                result.add(r);
            } catch (RuntimeException e) {
                warn("rentals.csv", lineNo, e);
            }
        }
        return result;
    }

    // ---------- helpers ----------

    private List<String> read(String name) throws IOException {
        Path file = dir.resolve(name);
        if (!Files.exists(file)) return new ArrayList<>();
        return Files.readAllLines(file, StandardCharsets.UTF_8);
    }

    private void write(String name, List<String> lines) throws IOException {
        Files.createDirectories(dir);
        Files.write(dir.resolve(name), lines, StandardCharsets.UTF_8);
    }

    /** Разделитель и переводы строк в тексте сломали бы формат файла. */
    private String clean(String text) {
        return text.replace(SEP, ",").replace("\n", " ");
    }

    private void warn(String file, int lineNo, Exception e) {
        System.err.println(file + ", строка " + lineNo + " пропущена: " + e.getMessage());
    }
}
