package org.example;

import javafx.beans.property.*;

public class BookingHistory {
    private final StringProperty customerName;
    private final IntegerProperty roomNumber;
    private final StringProperty checkIn;
    private final StringProperty checkOut;
    private final DoubleProperty totalAmount;

    public BookingHistory(String customerName, int roomNumber, String checkIn, String checkOut, double totalAmount) {
        this.customerName = new SimpleStringProperty(customerName);
        this.roomNumber   = new SimpleIntegerProperty(roomNumber);
        this.checkIn      = new SimpleStringProperty(checkIn);
        this.checkOut     = new SimpleStringProperty(checkOut);
        this.totalAmount  = new SimpleDoubleProperty(totalAmount);
    }

    public String getCustomerName() { return customerName.get(); }
    public StringProperty customerNameProperty() { return customerName; }

    public int getRoomNumber() { return roomNumber.get(); }
    public IntegerProperty roomNumberProperty() { return roomNumber; }

    public String getCheckIn() { return checkIn.get(); }
    public StringProperty checkInProperty() { return checkIn; }

    public String getCheckOut() { return checkOut.get(); }
    public StringProperty checkOutProperty() { return checkOut; }

    public double getTotalAmount() { return totalAmount.get(); }
    public DoubleProperty totalAmountProperty() { return totalAmount; }
}