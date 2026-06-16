package org.example;

public class Shift {
    private String id;
    private String day;
    private String type;
    private String assignedWorkerName;
    private String swapRequestedWithName; // למי רוצים להחליף
    private boolean isSwapPending = false;

    public Shift(String id, String day, String type) {
        this.id = id;
        this.day = day;
        this.type = type;
    }

    // Getters & Setters
    public String getAssignedWorkerName() { return assignedWorkerName; }
    public void setAssignedWorkerName(String name) { this.assignedWorkerName = name; }

    public boolean isSwapPending() { return isSwapPending; }
    public void setSwapPending(boolean swapPending) { isSwapPending = swapPending; }

    public String getSwapRequestedWithName() { return swapRequestedWithName; }
    public void setSwapRequestedWithName(String name) { this.swapRequestedWithName = name; }
}