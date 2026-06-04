package org.example;

public class Shift {
    private String id;
    private String day;
    private String type;
    private String assignedWorkerName;

    public Shift(String id, String day, String type) {
        this.id = id;
        this.day = day;
        this.type = type;
        this.assignedWorkerName = "Not Assigned Yet";
    }

    public String getId() { return id; }
    public String getDay() { return day; }
    public String getType() { return type; }
    public String getAssignedWorkerName() { return assignedWorkerName; }

    public void setAssignedWorkerName(String assignedWorkerName) {
        this.assignedWorkerName = assignedWorkerName;
    }

    @Override
    public String toString() {
        return "Shift [" + id + "] | Day: " + day + " | Type: " + type + " | Assigned Worker: " + assignedWorkerName;
    }
}