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
import repository.FileStorage;
import repository.InMemoryRepository;
import repository.Repository;
import service.RentalService;
import service.StandardPricing;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;

/** Точка входа: загрузка данных, создание сервиса, запуск меню. */
public class Main {

    public static void main(String[] args) {
        FileStorage storage = new FileStorage(Paths.get("data"));
        Repository<Vehicle> vehicles = new InMemoryRepository<>();
        Repository<Customer> customers = new InMemoryRepository<>();
        Repository<Rental> rentals = new InMemoryRepository<>();

        try {
            storage.loadVehicles().forEach(vehicles::add);
            storage.loadCustomers().forEach(customers::add);
            storage.loadRentals(vehicles, customers).forEach(rentals::add);
        } catch (IOException e) {
            System.err.println("Не удалось прочитать данные: " + e.getMessage());
        }

        RentalService service = new RentalService(vehicles, customers, rentals, new StandardPricing());
        if (service.isEmpty()) {
            seedDemoData(service);
        }
        new ConsoleMenu(service, storage).start();
    }

    /** При первом запуске заполняем демо-данными, чтобы было что показать. */
    private static void seedDemoData(RentalService s) {
        s.addVehicle(new Car(s.newVehicleId(), "Toyota", "Camry", 2021, "001ABC02", 30, 5));
        s.addVehicle(new LuxuryCar(s.newVehicleId(), "BMW", "7 Series", 2023, "777KZ02", 40, 5, true));
        s.addVehicle(new Truck(s.newVehicleId(), "MAN", "TGL", 2019, "123TRK02", 35, 5000));
        s.addVehicle(new Motorcycle(s.newVehicleId(), "Yamaha", "MT-07", 2022, "555MOTO", 25, 700));
        s.addCustomer(new Customer(s.newCustomerId(), "Алия Нурлан", "DL123456", "+77001234567"));
        s.addCustomer(new Customer(s.newCustomerId(), "Данияр Ахмет", "DL654321", "+77007654321"));
        try {
            LocalDate today = LocalDate.now();
            // закрытая аренда (для отчёта о выручке)
            Rental done = s.rentVehicle("C1", "V1", today.minusDays(20), 3);
            s.returnVehicle(done.getId(), today.minusDays(17));
            // просроченная аренда (для демонстрации штрафа)
            s.rentVehicle("C2", "V3", today.minusDays(10), 5);
        } catch (EntityNotFoundException | VehicleNotAvailableException | InvalidRentalPeriodException e) {
            System.err.println("Не удалось создать демо-данные: " + e.getMessage());
        }
        System.out.println("Первый запуск: добавлены демо-данные.");
    }
}
