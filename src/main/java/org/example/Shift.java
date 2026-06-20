package org.example;

public class Shift {
    private String id;
    private String day;
    private String type;
    private String assignedEmployeeName;
    private String swapRequestedWithName;
    private boolean isSwapPending = false;

    public Shift(String id, String day, String type) {
        this.id = id;
        this.day = day;
        this.type = type;
    }

    public String getAssignedEmployeeName() { return assignedEmployeeName; }
    public void setAssignedEmployeeName(String name) { this.assignedEmployeeName = name; }

    public boolean isSwapPending() { return isSwapPending; }
    public void setSwapPending(boolean swapPending) { isSwapPending = swapPending; }

    public String getSwapRequestedWithName() { return swapRequestedWithName; }
    public void setSwapRequestedWithName(String name) { this.swapRequestedWithName = name; }
}