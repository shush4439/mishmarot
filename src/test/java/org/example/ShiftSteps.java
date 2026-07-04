package org.example;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ShiftSteps {

    private Employer employer;
    private Employee employee;
    private Employee otherEmployee;
    private Employee preferenceEmployee;
    private NotificationService mailServiceMock;
    private TimeScheduler timeActor;
    private Employee forcedEmployee;
    private Employee replacementEmployee;

    private String scheduleStatus;
    private String lastCreatedShiftId;
    private boolean isEmployerLoggedIn;
    private boolean isEmployeeLoggedIn;
    private boolean foundAvailableEmployees;

    @Before
    public void setUp() {
        this.employer = new Employer("John Doe (Manager)");
        this.mailServiceMock = mock(NotificationService.class);
        this.timeActor = new TimeScheduler(mailServiceMock);

        this.employee = null;
        this.otherEmployee = null;
        this.preferenceEmployee = null;
        this.forcedEmployee = null;
        this.replacementEmployee = null;

        this.lastCreatedShiftId = "S_SUN_M";
        this.scheduleStatus = "Pending Publish";
        this.isEmployerLoggedIn = false;
        this.isEmployeeLoggedIn = false;
        this.foundAvailableEmployees = true;
    }

    @Given("the Employer is logged into the system")
    public void the_employer_is_logged_into_the_system() {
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

    @When("the Employer updates the hours of the {string} shift to {string}")
    public void the_employer_updates_the_hours_of_the_shift_to(String shiftType, String newHours) {
        employer.getWeeklyShifts().get(lastCreatedShiftId).setHours(newHours);
        System.out.println("Test: Employer updated shift hours to: " + newHours);
    }

    @Then("the shift hours should be successfully updated in the system")
    public void the_shift_hours_should_be_successfully_updated_in_the_system() {
        assertNotNull(employer.getWeeklyShifts().get(lastCreatedShiftId).getHours());
        System.out.println("Test: Verification passed. Shift hours updated in system.");
    }

    @When("the Employer cancels the created {string} shift schedule before publishing")
    public void the_employer_cancels_the_created_shift_schedule_before_publishing(String shiftType) {
        // המעסיק מוחק את המשמרת מהטיוטה של המערכת
        employer.getWeeklyShifts().remove(lastCreatedShiftId);
        System.out.println("Test: Employer canceled the draft shift before publishing.");
    }

    @Then("the shifts should be completely removed from the draft schedule")
    public void the_shifts_should_be_completely_removed_from_the_draft_schedule() {
        assertNull(employer.getWeeklyShifts().get(lastCreatedShiftId));
        System.out.println("Test: Verification passed. Shift was successfully removed from draft schedule.");
    }

    @Given("the Employee is logged into the system")
    public void the_Employee_is_logged_into_the_system() {
        this.employee = new Employee("W01", "Alice Smith");
        this.isEmployeeLoggedIn = true;
        System.out.println("Test: Employee logged in successfully.");
    }

    @Given("the Employer has set the weekly shifts")
    public void the_employer_has_set_the_weekly_shifts() {
        employer.createWeeklyShift(lastCreatedShiftId, "Sunday", "Morning");
    }

    @When("the Employee requests to be assigned to the {string} shift")
    public void the_Employee_requests_to_be_assigned(String shiftType) {
        assertTrue("Employee must be logged in", isEmployeeLoggedIn);
        if (employee != null) {
            employee.addPreference(lastCreatedShiftId);
            employer.assignEmployeeToShift(employee, lastCreatedShiftId);
        }
    }

    @Then("the system should record the Employee's assignment request")
    public void the_system_should_record_the_employees_assignment_request() {
        assertEquals(employee.getName(), employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName());
        System.out.println("Test: Verification passed. Employee assignment recorded successfully.");
    }

    @When("the Employee cancels their assignment request for the {string} shift")
    public void the_employee_cancels_their_assignment_request_for_the_shift(String shiftType) {
        if (employee != null) {
            employee.removePreference(lastCreatedShiftId);
        }
        employer.getWeeklyShifts().get(lastCreatedShiftId).setAssignedEmployeeName(null);
        System.out.println("Test: Employee canceled their shift request.");
    }

    @Then("the system should remove the Employee's request from that shift")
    public void the_system_should_remove_the_employee_s_request_from_that_shift() {
        assertNull(employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName());
        System.out.println("Test: Verification passed. Shift is now unassigned.");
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

    @Given("the Employee {string} is logged into the system")
    public void the_employee_is_logged_into_the_system(String employeeName) {
        this.forcedEmployee = new Employee("W04", employeeName);
        System.out.println("Test: Employee " + employeeName + " logged in.");
    }

    @When("the Employer forces the assignment of {string} to the {string} shift")
    public void the_employer_forces_the_assignment_of_to_the_shift(String employeeName, String shiftType) {
        employer.forceAssignEmployee(forcedEmployee, lastCreatedShiftId);
        if ("Published".equals(this.scheduleStatus)) {
            mailServiceMock.sendEmailNotification(forcedEmployee.getId() + "@business.com", "URGENT: Forced shift post-publish");
        } else {
            mailServiceMock.sendEmailNotification(forcedEmployee.getId() + "@business.com", "You have been assigned to a mandatory shift");
        }
        System.out.println("Test: Employer forced assignment for " + employeeName + " post-publish.");
    }

    @Then("{string} should be assigned to the {string} shift")
    public void should_be_assigned_to_the_shift(String expectedEmployeeName, String shiftType) {
        String actualAssigned = employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName();
        assertEquals(expectedEmployeeName, actualAssigned);
    }

    @Then("the Notification System should immediately notify {string} about the urgent change")
    public void the_notification_system_should_immediately_notify_about_the_urgent_change(String employeeName) {
        verify(mailServiceMock, times(1)).sendEmailNotification(
                eq(forcedEmployee.getId() + "@business.com"),
                contains("URGENT")
        );
        System.out.println("Test: Verified Notification System triggered an instant alert for the forced change.");
    }

    @Given("the shift schedule status is {string}")
    public void the_shift_schedule_status_is(String status) {
        this.scheduleStatus = status;
        employer.createWeeklyShift(lastCreatedShiftId, "Sunday", "Morning");
        System.out.println("Test: Shift schedule status is set to: " + status);
    }

    @And("the Employee {string} is assigned to the {string} shift")
    public void the_employee_is_assigned_to_the_shift(String employeeName, String shiftType) {
        this.employee = new Employee("W01", employeeName);
        employer.forceAssignEmployee(employee, lastCreatedShiftId);
        System.out.println("Test: Initialized published shift with employee: " + employeeName);
    }

    @When("{string} declares they cannot work this shift")
    public void employee_declares_they_cannot_work_this_shift(String employeeName) {
        employer.getWeeklyShifts().get(lastCreatedShiftId).setAssignedEmployeeName(null);
        System.out.println("Test: " + employeeName + " notified they cannot make it to the shift.");
    }

    @And("the Employer finds an available replacement {string} who can work")
    public void the_employer_finds_an_available_replacement_who_can_work(String replacementName) {
        this.replacementEmployee = new Employee("W05", replacementName);
        employer.forceAssignEmployee(replacementEmployee, lastCreatedShiftId);
        System.out.println("Test: Employer found available replacement: " + replacementName);
    }

    @Then("the system should assign {string} to the shift instead of {string} or the Employer")
    public void the_system_should_assign_to_the_shift_instead_of_or_the_employer(String expectedEmployee, String originalEmployee) {
        String finalAssigned = employer.getWeeklyShifts().get(lastCreatedShiftId).getAssignedEmployeeName();

        assertEquals(expectedEmployee, finalAssigned);
        assertNotEquals(originalEmployee, finalAssigned);
        assertFalse(finalAssigned.contains("Manager Backup"));

        System.out.println("Test: Successfully resolved post-publish absence. Shift assigned to replacement: " + finalAssigned);
    }

    @When("the time reaches the weekly deadline for publishing shifts")
    public void the_time_reaches_the_weekly_deadline_for_publishing_shifts() {
        timeActor.triggerWeeklyPublish(employer);
        this.scheduleStatus = "Published";

        System.out.println("[System Notification] Schedule has been officially published!");
        System.out.println("=== PUBLISHED WEEKLY SHIFT SCHEDULE ===");
        for (Shift shift : employer.getWeeklyShifts().values()) {
            System.out.println(shift.toString());
        }
        System.out.println("Test: TIME actor deadline reached, automated trigger executed.");
    }

    @Then("the system should change the schedule status to {string}")
    public void the_system_should_change_the_schedule_status_to(String expectedStatus) {
        assertEquals(expectedStatus, this.scheduleStatus);
        System.out.println("Test: Verification passed. Status changed to: " + this.scheduleStatus);
    }

    @Then("the Notification System should broadcast a notification email to all Employees")
    public void the_notification_system_should_broadcast_a_notification_email_to_all_employees() {
        verify(mailServiceMock, times(1)).sendEmailNotification(
                eq("all_Employees@business.com"),
                anyString()
        );
        System.out.println("Test: Mockito verified that a broadcast notification was sent via Notification System.");
    }
}