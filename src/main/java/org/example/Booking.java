package org.example;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class Booking {
    private final IntegerProperty bookingId;
    private final ObjectProperty<Customer> customer;
    private final ObjectProperty<Room> room;
    private final ObjectProperty<LocalDateTime> checkInTime;
    private boolean active;
    private double discountApplied;

    public Booking(int bookingId, Customer customer, Room room, LocalDateTime checkInTime) {
        this.bookingId   = new SimpleIntegerProperty(bookingId);
        this.customer    = new SimpleObjectProperty<>(customer);
        this.room        = new SimpleObjectProperty<>(room);
        this.checkInTime = new SimpleObjectProperty<>(checkInTime);
        this.active      = true;
        this.discountApplied = 0;
    }

    public int getBookingId() { return bookingId.get(); }
    public IntegerProperty bookingIdProperty() { return bookingId; }

    public Customer getCustomer() { return customer.get(); }
    public ObjectProperty<Customer> customerProperty() { return customer; }

    public Room getRoom() { return room.get(); }
    public ObjectProperty<Room> roomProperty() { return room; }

    public LocalDateTime getCheckInTime() { return checkInTime.get(); }
    public ObjectProperty<LocalDateTime> checkInTimeProperty() { return checkInTime; }

    public boolean isActive() { return active; }
    public void setActive(boolean a) { active = a; }

    public double getDiscountApplied() { return discountApplied; }
    public void setDiscountApplied(double d) { discountApplied = d; }

    public StringProperty customerNameProperty() {
        return new SimpleStringProperty(customer.get().getName());
    }
    public IntegerProperty roomNumberProperty() {
        return new SimpleIntegerProperty(room.get().getRoomNumber());
    }
    public StringProperty checkInStringProperty() {
        return new SimpleStringProperty(checkInTime.get().toString().replace("T", " ").substring(0, 19));
    }
}