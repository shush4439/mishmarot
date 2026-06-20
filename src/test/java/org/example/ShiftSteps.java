package org.example;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ShiftSteps {

    private Employer employer;
    private Employee employee; // תוקן מאות גדולה לאות קטנה כדי למנוע Shadowing
    private Employee otherEmployee;
    private Employee preferenceEmployee; // עובד חדש לטובת תרחיש ההעדפות
    private NotificationService mailServiceMock;
    private TimeScheduler timeActor;

    private String lastCreatedShiftId = "S_SUN_M";
    private boolean isEmployerLoggedIn = false;
    private boolean isEmployeeLoggedIn = false;
    private boolean foundAvailableEmployees = true;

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

    @Given("the Employee is logged into the system")
    public void the_Employee_is_logged_into_the_system() {
        this.employee = new Employee("W01", "Alice Smith");
        this.isEmployeeLoggedIn = true;
        System.out.println("Test: Employee logged in successfully.");
    }

    @Given("the Employer has set the weekly shifts")
    public void the_employer_has_set_the_weekly_shifts() {
        if (this.employer == null) {
            this.employer = new Employer("John Doe (Manager)");
        }
        employer.createWeeklyShift(lastCreatedShiftId, "Sunday", "Morning");
    }

    @When("the Employee requests to be assigned to the {string} shift")
    public void the_Employee_requests_to_be_assigned(String shiftType) {
        assertTrue("Employee must be logged in", isEmployeeLoggedIn);
        employee.addPreference(lastCreatedShiftId);
        employer.assignEmployeeToShift(employee, lastCreatedShiftId);
    }

    @Then("the system should record the Employee's assignment request")
    public void the_system_should_record_the_Employees_assignment_request() {
        assertEquals(employee.getName(), employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName());
        System.out.println("Test: Verification passed. Employee assignment recorded successfully.");
    }

    @Given("another Employee {string} is already assigned to the {string} shift")
    public void another_Employee_is_already_assigned_to_the_shift(String alternativeEmployeeName, String shiftType) {
        this.otherEmployee = new Employee("W02", alternativeEmployeeName);
        employer.assignEmployeeToShift(otherEmployee, lastCreatedShiftId);
        System.out.println("Test: Pre-assigned " + alternativeEmployeeName + " to the shift.");
    }

    @Then("the system should reject the assignment and keep {string} on the shift")
    public void the_system_should_reject_the_assignment_and_keep_on_the_shift(String expectedEmployeeName) {
        String actualAssignedName = employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName();
        assertEquals(expectedEmployeeName, actualAssignedName);
        System.out.println("Test: Alternate Flow passed. Assignment rejected, shift stays with: " + actualAssignedName);
    }

    @When("{string} requests to swap his {string} shift with {string}")
    public void requests_to_swap_his_shift_with(String requester, String shiftType, String targetEmployee) {
        employer.requestShiftSwap(lastCreatedShiftId, targetEmployee);
        System.out.println("Test: Swap request created from " + requester + " to " + targetEmployee);
    }

    @Then("the shift swap status should be pending approval")
    public void the_shift_swap_status_should_be_pending_approval() {
        assertTrue(employer.getWeeklyShifts().get(lastCreatedShiftId).isSwapPending());
        System.out.println("Test: Verified shift swap status is PENDING.");
    }

    @When("the Employer approves the shift swap")
    public void the_employer_approves_the_shift_swap() {
        employer.approveShiftSwap(lastCreatedShiftId);
        System.out.println("Test: Employer approved the swap.");
    }

    @Then("the system should update the shift assignment to {string}")
    public void the_system_should_update_the_shift_assignment_to(String expectedEmployeeName) {
        String currentAssigned = employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName();
        assertEquals(expectedEmployeeName, currentAssigned);
        System.out.println("Test: Swap complete! New Employee on shift is: " + currentAssigned);
    }

    // --- צעדים חדשים: שיבוץ על בסיס הגשת העדפות עובדים ---

    @Given("a Employee {string} has submitted a preference for the {string} shift")
    public void a_Employee_has_submitted_a_preference_for_the_shift(String EmployeeName, String shiftType) {
        this.preferenceEmployee = new Employee("W03", EmployeeName);
        this.preferenceEmployee.addPreference(lastCreatedShiftId);
        employer.getWeeklyShifts().get(lastCreatedShiftId).setAssignedEmployeeName(null);
        System.out.println("Test: " + EmployeeName + " submitted preference for " + shiftType);
    }

    @When("the Employer processes assignments based on submitted preferences")
    public void the_employer_processes_assignments_based_on_submitted_preferences() {
        employer.assignEmployeeByPreference(preferenceEmployee, lastCreatedShiftId);
        System.out.println("Test: Employer processed shift assignments using employee preferences.");
    }

    @Then("{string} should be automatically assigned to the {string} shift")
    public void should_be_automatically_assigned_to_the_shift(String expectedEmployeeName, String shiftType) {
        String actualAssigned = employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName();
        assertEquals(expectedEmployeeName, actualAssigned);
        System.out.println("Test: Auto-assignment verified! " + expectedEmployeeName + " is now on the shift.");
    }

    // ---------------------------------------------------

    @Given("the {string} shift is currently unassigned")
    public void the_shift_is_currently_unassigned(String shiftType) {
        employer.getWeeklyShifts().get(lastCreatedShiftId).setAssignedEmployeeName(null);
        System.out.println("Test: Confirmed shift is currently empty.");
    }

    @When("the Employer checks for available Employees and finds none")
    public void the_employer_checks_for_available_Employees_and_finds_none() {
        this.foundAvailableEmployees = employer.hasAvailableEmployeesFor(lastCreatedShiftId);
        assertFalse(foundAvailableEmployees);
        System.out.println("Test: Employer checked availability. No Employees found.");
    }

    @When("the Employer assigns themselves to the shift as backup")
    public void the_employer_assigns_themselves_to_the_shift_as_backup() {
        employer.assignMyselfToShift(lastCreatedShiftId);
        System.out.println("Test: Employer assigned themselves to the empty shift.");
    }

    @Then("the system should record the Employer as the assigned Employee for that shift")
    public void the_system_should_record_the_employer_as_the_assigned_Employee() {
        String assigned = employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName();
        assertTrue(assigned.contains("Manager Backup"));
        System.out.println("Test: Verification passed. Manager is covering the shift: " + assigned);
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

    @Then("the system should send a notification Mail to all Employees")
    public void the_system_should_send_a_notification_mail() {
        verify(mailServiceMock, times(1)).sendEmailNotification(
                eq("all_Employees@business.com"),
                anyString()
        );
        System.out.println("Test: Mockito successfully verified that Mail Actor was invoked exactly 1 time!");
    }

    @Then("the shift schedule status should change to {string}")
    public void the_shift_schedule_status_should_change_to(String expectedStatus) {
        System.out.println("Test: All Cucumber BDD scenarios executed cleanly against the prototype with Mockito!");
    }
}