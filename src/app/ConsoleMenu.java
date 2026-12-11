package app;

import exception.EntityNotFoundException;
import exception.InvalidRentalPeriodException;
import exception.VehicleNotAvailableException;
import model.Car;
import model.Customer;
import model.LuxuryCar;
import model.Motorcycle;
import model.Rental;
import model.Truck;
import model.Vehicle;
import model.VehicleType;
import repository.FileStorage;
import service.LongTermDiscountPricing;
import service.RentalService;
import service.StandardPricing;
import service.WeekendPricing;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Консольный интерфейс. Только ввод/вывод, вся логика в RentalService. */
public class ConsoleMenu {

    private final RentalService service;
    private final FileStorage storage;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(RentalService service, FileStorage storage) {
        this.service = service;
        this.storage = storage;
    }

    public void start() {
        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Выбор: ", 0, 8);
                switch (choice) {
                    case 1 -> addVehicle();
                    case 2 -> addCustomer();
                    case 3 -> listVehicles();
                    case 4 -> search();
                    case 5 -> rent();
                    case 6 -> giveBack();
                    case 7 -> reports();
                    case 8 -> changePricing();
                    case 0 -> running = false;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nВвод завершён.");
        }
        save();
        System.out.println("Данные сохранены. До свидания!");
    }

    private void printMenu() {
        System.out.println("\n===== АРЕНДА АВТО (тариф: " + service.getPricing().getName() + ") =====");
        System.out.println("1. Добавить авто");
        System.out.println("2. Добавить клиента");
        System.out.println("3. Список авто");
        System.out.println("4. Поиск");
        System.out.println("5. Выдать авто в аренду");
        System.out.println("6. Принять авто из аренды");
        System.out.println("7. Отчёты");
        System.out.println("8. Сменить тариф");
        System.out.println("0. Сохранить и выйти");
    }

    // ---------- пункты меню ----------

    private void addVehicle() {
        System.out.println("Тип: 1-Легковой, 2-Люкс, 3-Грузовик, 4-Мотоцикл");
        int type = readInt("Тип: ", 1, 4);
        String brand = readLine("Марка: ");
        String model = readLine("Модель: ");
        int year = readInt("Год: ", 1900, 2100);
        String plate = readLine("Гос. номер: ");
        double rate = readDouble("Базовая цена за день: ");
        String id = service.newVehicleId();
        try {
            Vehicle v;
            switch (type) {
                case 1 -> v = new Car(id, brand, model, year, plate, rate, readInt("Мест: ", 1, 20));
                case 2 -> v = new LuxuryCar(id, brand, model, year, plate, rate,
                        readInt("Мест: ", 1, 20), readLine("С водителем? (да/нет): ").equalsIgnoreCase("да"));
                case 3 -> v = new Truck(id, brand, model, year, plate, rate, readDouble("Грузоподъёмность, кг: "));
                default -> v = new Motorcycle(id, brand, model, year, plate, rate, readInt("Объём двигателя, см3: ", 1, 5000));
            }
            service.addVehicle(v);
            save();
            System.out.println("Добавлено: [" + v.getId() + "] " + v);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка данных: " + e.getMessage());
        }
    }

    private void addCustomer() {
        String name = readLine("Имя: ");
        String license = readLine("Номер прав: ");
        String phone = readLine("Телефон: ");
        try {
            Customer c = new Customer(service.newCustomerId(), name, license, phone);
            service.addCustomer(c);
            save();
            System.out.println("Добавлен: [" + c.getId() + "] " + c);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка данных: " + e.getMessage());
        }
    }

    private void listVehicles() {
        System.out.println("Сортировка: 1-по цене, 2-по году (новые сверху), 3-по марке");
        int s = readInt("Выбор: ", 1, 3);
        Comparator<Vehicle> comparator = switch (s) {
            case 1 -> Comparator.naturalOrder(); // Comparable в Vehicle
            case 2 -> Comparator.comparingInt(Vehicle::getYear).reversed();
            default -> Comparator.comparing(Vehicle::getBrand, String.CASE_INSENSITIVE_ORDER);
        };
        printVehicles(service.getVehiclesSorted(comparator));
    }

    private void search() {
        System.out.println("1-по марке, 2-доступные по типу");
        if (readInt("Выбор: ", 1, 2) == 1) {
            printVehicles(service.searchByBrand(readLine("Марка (или часть): ")));
        } else {
            System.out.println("Тип: 0-любой, 1-Легковой, 2-Люкс, 3-Грузовик, 4-Мотоцикл");
            int t = readInt("Тип: ", 0, 4);
            VehicleType type = (t == 0) ? null : VehicleType.values()[t - 1];
            printVehicles(service.findAvailable(type));
        }
    }

    private void rent() {
        printVehicles(service.findAvailable(null));
        System.out.println("Клиенты:");
        service.getAllCustomers().forEach(c -> System.out.println("  [" + c.getId() + "] " + c));
        String customerId = readLine("Id клиента: ");
        String vehicleId = readLine("Id авто: ");
        int days = readInt("На сколько дней: ", 1, 1000);
        try {
            Rental r = service.rentVehicle(customerId, vehicleId, days);
            save();
            System.out.printf("Оформлено: %s%nСтоимость: %.2f%n", r, r.getTotalCost());
        } catch (EntityNotFoundException | VehicleNotAvailableException | InvalidRentalPeriodException e) {
            System.out.println("Не удалось оформить: " + e.getMessage());
        }
    }

    private void giveBack() {
        List<Rental> active = service.getActiveRentals();
        if (active.isEmpty()) {
            System.out.println("Активных аренд нет.");
            return;
        }
        active.forEach(r -> System.out.println("  " + r + (r.isOverdue() ? "  [ПРОСРОЧЕНА]" : "")));
        String id = readLine("Id аренды: ");
        try {
            double total = service.returnVehicle(id);
            save();
            System.out.printf("Авто принято. Итоговая стоимость (со штрафом, если был): %.2f%n", total);
        } catch (EntityNotFoundException | InvalidRentalPeriodException e) {
            System.out.println("Не удалось принять: " + e.getMessage());
        }
    }

    private void reports() {
        System.out.println("1-Выручка по типам, 2-Топ-3 авто, 3-Просроченные, 4-Клиенты");
        switch (readInt("Выбор: ", 1, 4)) {
            case 1 -> {
                service.revenueByType().forEach((type, sum) -> System.out.printf("  %-10s %.2f%n", type, sum));
                System.out.printf("  ИТОГО: %.2f%n", service.totalRevenue());
            }
            case 2 -> {
                List<Map.Entry<Vehicle, Long>> top = service.topRentedVehicles(3);
                if (top.isEmpty()) System.out.println("  Аренд пока не было.");
                top.forEach(e -> System.out.println("  " + e.getKey().getBrand() + " " + e.getKey().getModel()
                        + " (" + e.getKey().getPlate() + "): " + e.getValue() + " раз(а)"));
            }
            case 3 -> {
                List<Rental> overdue = service.overdueRentals();
                if (overdue.isEmpty()) System.out.println("  Просроченных аренд нет.");
                overdue.forEach(r -> System.out.println("  " + r + ", дней просрочки: " + r.getLateDays()));
            }
            default -> {
                if (service.uniqueRenters().isEmpty()) System.out.println("  Пока никто не арендовал.");
                service.uniqueRenters().forEach(c -> System.out.println("  " + c));
            }
        }
    }

    private void changePricing() {
        System.out.println("1-Стандартный, 2-Скидка за долгий срок, 3-Выходной");
        switch (readInt("Выбор: ", 1, 3)) {
            case 1 -> service.setPricing(new StandardPricing());
            case 2 -> service.setPricing(new LongTermDiscountPricing());
            default -> service.setPricing(new WeekendPricing());
        }
        System.out.println("Тариф: " + service.getPricing().getName());
    }

    // ---------- вывод и сохранение ----------

    private void printVehicles(List<Vehicle> list) {
        if (list.isEmpty()) {
            System.out.println("  Ничего не найдено.");
            return;
        }
        for (Vehicle v : list) {
            System.out.println("  [" + v.getId() + "] " + v + (v.isAvailable() ? "" : "  (в аренде)"));
        }
    }

    private void save() {
        try {
            storage.saveVehicles(service.getAllVehicles());
            storage.saveCustomers(service.getAllCustomers());
            storage.saveRentals(service.getAllRentals());
        } catch (IOException e) {
            System.out.println("Не удалось сохранить данные: " + e.getMessage());
        }
    }

    // ---------- безопасный ввод: программа не падает от неверного ввода ----------

    private String readLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Поле не может быть пустым.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt);
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) return n;
                System.out.println("Введите число от " + min + " до " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Это не число, попробуйте ещё раз.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            String s = readLine(prompt).replace(',', '.');
            try {
                double d = Double.parseDouble(s);
                if (d > 0) return d;
                System.out.println("Число должно быть больше 0.");
            } catch (NumberFormatException e) {
                System.out.println("Это не число, попробуйте ещё раз.");
            }
        }
    }
}
