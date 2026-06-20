package org.example;

public class TimeScheduler {
    private NotificationService mailService;

    public TimeScheduler(NotificationService mailService) {
        this.mailService = mailService;
    }

    public void triggerWeeklyPublish(Employer employer) {
        System.out.println("\n[TIME Actor]: Weekly publishing schedule triggered!");
        System.out.println("=== PUBLISHED WEEKLY SHIFT SCHEDULE ===");

        for (Shift shift : employer.getWeeklyShifts().values()) {
            System.out.println(shift.toString());
        }

        mailService.sendEmailNotification("all_Employees@business.com", "The weekly shift schedule has been published! Please log in to check your assignments.");
    }
}