package org.example;

public class Shift {
    private String id;
    private String day;
    private String type;
    private String assignedEmployeeName;
    private String swapRequestedWithName;
    private boolean isSwapPending = false;
    private String hours;

    public Shift(String id, String day, String type) {
        this.id = id;
        this.day = day;
        this.type = type;
        this.hours = "8";
    }

    public String getHours() { return hours; }
    public void setHours(String hours) { this.hours = hours; }

    public String getId() { return id; }
    public String getDay() { return day; }
    public String getType() { return type; }

    public String getAssignedEmployeeName() { return assignedEmployeeName; }
    public void setAssignedEmployeeName(String name) {
        this.assignedEmployeeName = name;
        if (name == null) {
            clearSwapRequest();
        }
    }

    public boolean isSwapPending() { return isSwapPending; }
    public void setSwapPending(boolean swapPending) { this.isSwapPending = swapPending; }

    public String getSwapRequestedWithName() { return swapRequestedWithName; }
    public void setSwapRequestedWithName(String name) { this.swapRequestedWithName = name; }

    public void clearSwapRequest() {
        this.isSwapPending = false;
        this.swapRequestedWithName = null;
    }

    @Override
    public String toString() {
        return "📅 Shift{" +
                "id='" + id + '\'' +
                ", day='" + day + '\'' +
                ", type='" + type + '\'' +
                ", hours='" + hours + '\'' +
                ", assignedEmployee='" + (assignedEmployeeName != null ? assignedEmployeeName : "Unassigned") + '\'' +
                ", swapPending=" + isSwapPending +
                '}';
    }
}