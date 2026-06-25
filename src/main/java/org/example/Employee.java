package org.example;

import java.util.ArrayList;
import java.util.List;

public class Employee {
    private final String id;
    private final String name;
    private final List<String> preferences = new ArrayList<>();

    public Employee(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addPreference(String shiftId) {
        if (!preferences.contains(shiftId)) {
            this.preferences.add(shiftId);
        }
    }

    public void removePreference(String shiftId) {
        this.preferences.remove(shiftId);
    }

    public boolean prefersShift(String shiftId) {
        return preferences.contains(shiftId);
    }

    public String getName() { return name; }
    public String getId() { return id; }

    public List<String> getPreferences() { return preferences; }
}