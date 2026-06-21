package org.example;

import java.util.HashMap;
import java.util.Map;

public class Employer {
    private String name;
    private Map<String, Shift> weeklyShifts = new HashMap<>();

    public Employer(String name) {
        this.name = name;
    }

    public void createWeeklyShift(String id, String day, String type) {
        weeklyShifts.put(id, new Shift(id, day, type));
    }

    public void assignEmployeeToShift(Employee employee, String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        // חזר למצב המקורי: משבץ אך ורק אם המשמרת פנויה לחלוטין!
        if (shift != null && shift.getAssignedEmployeeName() == null) {
            shift.setAssignedEmployeeName(employee.getName());
        }
    }

    public void forceAssignEmployee(Employee employee, String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null) {
            // המנהל קובע עובדה בשטח ודורס את השיבוץ הקיים (משמש לשיבוץ כפוי ומחליפים)
            shift.setAssignedEmployeeName(employee.getName());
        }
    }

    public void requestShiftSwap(String shiftId, String targetEmployeeName) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null && shift.getAssignedEmployeeName() != null) {
            shift.setSwapPending(true);
            shift.setSwapRequestedWithName(targetEmployeeName);
        }
    }

    public void approveShiftSwap(String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null && shift.isSwapPending()) {
            shift.setAssignedEmployeeName(shift.getSwapRequestedWithName());
            shift.setSwapPending(false);
            shift.setSwapRequestedWithName(null);
        }
    }

    public boolean hasAvailableEmployeesFor(String shiftId) {
        return false;
    }

    public void assignMyselfToShift(String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null) {
            shift.setAssignedEmployeeName(this.name + " (Manager Backup)");
        }
    }

    public Map<String, Shift> getWeeklyShifts() { return weeklyShifts; }
    public String getName() { return name; }

    public void assignEmployeeByPreference(Employee employee, String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null && shift.getAssignedEmployeeName() == null) {
            if (employee.prefersShift(shiftId)) {
                shift.setAssignedEmployeeName(employee.getName());
            }
        }
    }
}