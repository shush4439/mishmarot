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

    public void assignWorkerToShift(Worker worker, String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null && shift.getAssignedWorkerName() == null) {
            shift.setAssignedWorkerName(worker.getName());
        }
    }

    // --- לוגיקה חדשה להחלפת משמרות ---
    public void requestShiftSwap(String shiftId, String targetWorkerName) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null && shift.getAssignedWorkerName() != null) {
            shift.setSwapPending(true);
            shift.setSwapRequestedWithName(targetWorkerName);
        }
    }

    public void approveShiftSwap(String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null && shift.isSwapPending()) {
            shift.setAssignedWorkerName(shift.getSwapRequestedWithName());
            shift.setSwapPending(false);
            shift.setSwapRequestedWithName(null);
        }
    }

    // --- לוגיקה חדשה למציאת מחליף / שיבוץ עצמי ---
    public boolean hasAvailableWorkersFor(String shiftId) {
        // סימולציה: נניח שאין עובדים פנויים בשלב זה
        return false;
    }

    public void assignMyselfToShift(String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null) {
            shift.setAssignedWorkerName(this.name + " (Manager Backup)");
        }
    }

    public Map<String, Shift> getWeeklyShifts() { return weeklyShifts; }
    public String getName() { return name; }
    public void assignWorkerByPreference(Worker worker, String shiftId) {
        Shift shift = weeklyShifts.get(shiftId);
        if (shift != null && shift.getAssignedWorkerName() == null) {
            if (worker.prefersShift(shiftId)) {
                shift.setAssignedWorkerName(worker.getName());
            }
        }
    }
}