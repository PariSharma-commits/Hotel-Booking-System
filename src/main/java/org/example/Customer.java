package org.example;

import javafx.beans.property.*;

public class Customer {
    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty phone;
    private final StringProperty email;
    private final IntegerProperty loyaltyPoints;

    public Customer(int id, String name, String phone, String email) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.phone = new SimpleStringProperty(phone);
        this.email = new SimpleStringProperty(email);
        this.loyaltyPoints = new SimpleIntegerProperty(0);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }

    public String getPhone() { return phone.get(); }
    public StringProperty phoneProperty() { return phone; }

    public String getEmail() { return email.get(); }
    public StringProperty emailProperty() { return email; }

    public int getLoyaltyPoints() { return loyaltyPoints.get(); }
    public IntegerProperty loyaltyPointsProperty() { return loyaltyPoints; }
    public void setLoyaltyPoints(int p) { loyaltyPoints.set(p); }
    public void addLoyaltyPoints(int p) { loyaltyPoints.set(loyaltyPoints.get() + p); }

    public String getTier() {
        int pts = getLoyaltyPoints();
        if (pts >= 5000) return "Platinum";
        if (pts >= 2000) return "Gold";
        return "Silver";
    }

    public StringProperty tierProperty() {
        return new SimpleStringProperty(getTier());
    }
}