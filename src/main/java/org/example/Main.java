package org.example;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== STARTING SMART SHIFT MANAGEMENT SYSTEM PROTOTYPE ===");

        NotificationService mailService = new NotificationService() {
            @Override
            public void sendEmailNotification(String recipientEmail, String content) {
                System.out.println("[Mail Simulation] Sending email to: " + recipientEmail);
                System.out.println("[Mail Simulation] Content: " + content);
            }
        };

        TimeScheduler timeActor = new TimeScheduler(mailService);

        Employer employer = new Employer("John Doe (Manager)");
        Employee Employee1 = new Employee("W01", "Alice Smith");
        Employee Employee2 = new Employee("W02", "Bob Jones");

        System.out.println("\n--- Step 1: Employer defines shifts ---");
        employer.createWeeklyShift("S_SUN_M", "Sunday", "Morning");
        employer.createWeeklyShift("S_SUN_E", "Sunday", "Evening");
        employer.createWeeklyShift("S_MON_M", "Monday", "Morning");

        System.out.println("\n--- Step 2: Employees submit their preferences ---");
        Employee1.addPreference("S_SUN_M");
        Employee2.addPreference("S_SUN_E");

        System.out.println("\n--- Step 3: Employer assigns Employees ---");
        employer.assignEmployeeToShift(Employee1, "S_SUN_M");
        employer.assignEmployeeToShift(Employee2, "S_SUN_E");

        System.out.println("\n--- Step 4: Time scheduler automatically publishes schedule ---");
        timeActor.triggerWeeklyPublish(employer);

        System.out.println("=== PROTOTYPE SIMULATION COMPLETED SUCCESSFULLY ===");
    }
}