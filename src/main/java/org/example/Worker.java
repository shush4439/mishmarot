package org.example;
import java.util.ArrayList;
import java.util.List;

public class Worker {
    private String id;
    private String name;
    private List<String> preferences = new ArrayList<>();

    public Worker(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addPreference(String shiftId) {
        this.preferences.add(shiftId);
    }

    public boolean prefersShift(String shiftId) {
        return preferences.contains(shiftId);
    }

    public String getName() { return name; }
    public String getId() { return id; }
}