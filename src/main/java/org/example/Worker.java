package org.example;

import java.util.ArrayList;
import java.util.List;

public class Worker {
    private String id;
    private String name;
    private List<String> preferences;

    public Worker(String id, String name) {
        this.id = id;
        this.name = name;
        this.preferences = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<String> getPreferences() { return preferences; }

    public void addPreference(String shiftId) {
        this.preferences.add(shiftId);
        System.out.println("Worker " + name + " submitted preference for shift: " + shiftId);
    }
}