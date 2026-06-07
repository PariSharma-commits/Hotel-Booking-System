package org.example;

import javafx.beans.property.*;

public class MaintenanceLog {
    private final IntegerProperty roomNumber;
    private final StringProperty issue;
    private final StringProperty date;

    public MaintenanceLog(int roomNumber, String issue, String date) {
        this.roomNumber = new SimpleIntegerProperty(roomNumber);
        this.issue      = new SimpleStringProperty(issue);
        this.date       = new SimpleStringProperty(date);
    }

    public int getRoomNumber() { return roomNumber.get(); }
    public IntegerProperty roomNumberProperty() { return roomNumber; }

    public String getIssue() { return issue.get(); }
    public StringProperty issueProperty() { return issue; }

    public String getDate() { return date.get(); }
    public StringProperty dateProperty() { return date; }
}