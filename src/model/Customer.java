package model;

import java.util.Objects;

/** Клиент. equals/hashCode по id, чтобы Set<Customer> не хранил дубликаты. */
public class Customer implements Identifiable {

    private final String id;
    private String name;
    private String licenseNumber;
    private String phone;

    public Customer(String id, String name, String licenseNumber, String phone) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Id не может быть пустым");
        this.id = id;
        setName(name);
        setLicenseNumber(licenseNumber);
        setPhone(phone);
    }

    @Override
    public String getId() { return id; }

    public String getName() { return name; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getPhone() { return phone; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Имя не может быть пустым");
        this.name = name;
    }

    public void setLicenseNumber(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.isBlank())
            throw new IllegalArgumentException("Номер прав не может быть пустым");
        this.licenseNumber = licenseNumber;
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("[0-9+\\- ]{6,15}"))
            throw new IllegalArgumentException("Некорректный телефон");
        this.phone = phone;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        return id.equals(((Customer) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return name + " (права: " + licenseNumber + ", тел: " + phone + ")";
    }
}
