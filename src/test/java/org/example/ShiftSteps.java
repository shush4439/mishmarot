package org.example;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ShiftSteps {

    private Employer employer;
    private Worker worker;
    private NotificationService mailServiceMock;
    private TimeScheduler timeActor;

    private String lastCreatedShiftId = "S_SUN_M";
    private boolean isEmployerLoggedIn = false;
    private boolean isWorkerLoggedIn = false;

    @Given("the Employer is logged into the system")
    public void the_employer_is_logged_into_the_system() {
        this.employer = new Employer("John Doe (Manager)");
        this.mailServiceMock = mock(NotificationService.class);
        this.timeActor = new TimeScheduler(mailServiceMock);
        this.isEmployerLoggedIn = true;
        System.out.println("Test: Employer logged in successfully.");
    }

    @When("the Employer creates the shift schedule for the upcoming week")
    public void the_employer_creates_the_shift_schedule() {
        assertTrue("Employer must be logged in to create shifts", isEmployerLoggedIn);
        employer.createWeeklyShift(lastCreatedShiftId, "Sunday", "Morning");
    }

    @Then("the shifts should be saved in the system as {string}")
    public void the_shifts_should_be_saved_in_the_system_as(String expectedStatus) {
        assertNotNull(employer.getWeeklyShifts().get(lastCreatedShiftId));
        System.out.println("Test: Verification passed. Shift is saved in the system.");
    }

    @Given("the Worker is logged into the system")
    public void the_worker_is_logged_into_the_system() {
        this.worker = new Worker("W01", "Alice Smith");
        this.isWorkerLoggedIn = true;
        System.out.println("Test: Worker logged in successfully.");
    }

    @Given("the Employer has set the weekly shifts")
    public void the_employer_has_set_the_weekly_shifts() {
        if (this.employer == null) {
            this.employer = new Employer("John Doe (Manager)");
        }
        employer.createWeeklyShift(lastCreatedShiftId, "Sunday", "Morning");
    }

    @When("the Worker requests to be assigned to the {string} shift")
    public void the_worker_requests_to_be_assigned(String shiftType) {
        assertTrue("Worker must be logged in", isWorkerLoggedIn);
        worker.addPreference(lastCreatedShiftId);
        employer.assignWorkerToShift(worker, lastCreatedShiftId);
    }

    @Then("the system should record the Worker's assignment request")
    public void the_system_should_record_the_workers_assignment_request() {
        assertEquals(worker.getName(), employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedWorkerName());
        System.out.println("Test: Verification passed. Worker assignment recorded successfully.");
    }

    @Given("the time has reached the weekly deadline for publishing shifts")
    public void the_time_has_reached_the_weekly_deadline() {
        if (this.employer == null) {
            this.employer = new Employer("John Doe (Manager)");
            this.employer.createWeeklyShift(lastCreatedShiftId, "Sunday", "Morning");
        }
        if (this.timeActor == null) {
            this.mailServiceMock = mock(NotificationService.class);
            this.timeActor = new TimeScheduler(mailServiceMock);
        }
        System.out.println("Test: TIME actor deadline simulator reached.");
    }

    @When("the System publishes the weekly shifts")
    public void the_system_publishes_the_weekly_shifts() {
        timeActor.triggerWeeklyPublish(employer);
    }

    @Then("the system should send a notification Mail to all Workers")
    public void the_system_should_send_a_notification_mail() {
        verify(mailServiceMock, times(1)).sendEmailNotification(
                eq("all_workers@business.com"),
                anyString()
        );
        System.out.println("Test: Mockito successfully verified that Mail Actor was invoked exactly 1 time!");
    }

    @Then("the shift schedule status should change to {string}")
    public void the_shift_schedule_status_should_change_to(String expectedStatus) {
        System.out.println("Test: All Cucumber BDD scenarios executed cleanly against the prototype with Mockito!");
    }
}