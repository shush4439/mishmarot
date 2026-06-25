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
        Employee employee1 = new Employee("W01", "Alice Smith");
        Employee employee2 = new Employee("W02", "Bob Jones");
        Employee employee3 = new Employee("W04", "Dave Miller");

        System.out.println("\n--- Step 1: Employer defines shifts & updates hours ---");
        employer.createWeeklyShift("S_SUN_M", "Sunday", "Morning");
        employer.createWeeklyShift("S_SUN_E", "Sunday", "Evening");

        Shift sunMorning = employer.getWeeklyShifts().get("S_SUN_M");
        if (sunMorning != null) {
            sunMorning.setHours("07:00-15:00"); // עובד מצוין עם String!
            System.out.println("Updated S_SUN_M hours to: " + sunMorning.getHours());
        }

        System.out.println("\n--- Step 2: Employee submits and cancels preference before publish ---");
        employee1.addPreference("S_SUN_M");
        employer.assignEmployeeToShift(employee1, "S_SUN_M");
        System.out.println("Assigned: " + sunMorning.getAssignedEmployeeName());

        employee1.removePreference("S_SUN_M");
        sunMorning.setAssignedEmployeeName(null);
        System.out.println("After cancellation, assigned to S_SUN_M: " + sunMorning.getAssignedEmployeeName());

        System.out.println("\n--- Step 3: Regular assignments based on preferences ---");
        employee2.addPreference("S_SUN_E");
        employer.assignEmployeeToShift(employee2, "S_SUN_E");

        System.out.println("\n--- Step 4: Time scheduler automatically publishes schedule ---");
        timeActor.triggerWeeklyPublish(employer);
        System.out.println("Schedule status is now: Published");

        System.out.println("\n--- Step 5: Post-Publish Urgent Force Assign & Notification ---");
        employer.forceAssignEmployee(employee3, "S_SUN_M");
        System.out.println("Forced assignment: S_SUN_M is now assigned to " + sunMorning.getAssignedEmployeeName());

        mailService.sendEmailNotification(
                employee3.getId() + "@business.com",
                "URGENT: Forced shift post-publish (Shift hours: " + sunMorning.getHours() + ")"
        );

        System.out.println("\n=== PROTOTYPE SIMULATION COMPLETED SUCCESSFULLY ===");
    }
}