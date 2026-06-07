package org.example;

import javafx.beans.property.*;

public class Room {
    private final IntegerProperty roomNumber;
    private final StringProperty type;
    private final DoubleProperty price;
    private final StringProperty status;

    public Room(int roomNumber, String type, double price, String status) {
        this.roomNumber = new SimpleIntegerProperty(roomNumber);
        this.type = new SimpleStringProperty(type);
        this.price = new SimpleDoubleProperty(price);
        this.status = new SimpleStringProperty(status);
    }

    public int getRoomNumber() { return roomNumber.get(); }
    public IntegerProperty roomNumberProperty() { return roomNumber; }

    public String getType() { return type.get(); }
    public StringProperty typeProperty() { return type; }
    public void setType(String t) { type.set(t); }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }
    public void setPrice(double p) { price.set(p); }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }
    public void setStatus(String s) { status.set(s); }
}