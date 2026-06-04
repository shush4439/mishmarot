package org.example;

import java.util.HashMap;
import java.util.Map;

public class Employer {
    private String name;
    private Map<String, Shift> weeklyShifts;

    public Employer(String name) {
        this.name = name;
        this.weeklyShifts = new HashMap<>();
    }

    public void createWeeklyShift(String id, String day, String type) {
        Shift newShift = new Shift(id, day, type);
        weeklyShifts.put(id, newShift);
        System.out.println("Employer " + name + " created a new shift: " + day + " (" + type + ")");
    }

    public void assignWorkerToShift(Worker worker, String shiftId) {
        if (!weeklyShifts.containsKey(shiftId)) {
            System.out.println("Error: Shift ID " + shiftId + " does not exist.");
            return;
        }

        if (worker.getPreferences().contains(shiftId)) {
            Shift shift = weeklyShifts.get(shiftId);
            shift.setAssignedWorkerName(worker.getName());
            System.out.println("SUCCESS: Worker " + worker.getName() + " assigned to preferred shift " + shiftId);
        } else {
            System.out.println("WARNING / REJECTED: Cannot assign " + worker.getName() + " to shift " + shiftId + " because it is NOT in their preferences!");
        }
    }

    public Map<String, Shift> getWeeklyShifts() {
        return this.weeklyShifts;
    }
}