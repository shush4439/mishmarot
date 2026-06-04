Feature: Smart Shift Management System

  Scenario: Setting weekly shifts
    Given the Employer is logged into the system
    When the Employer creates the shift schedule for the upcoming week
    Then the shifts should be saved in the system as "Pending Publish"

  Scenario: Assigning to shifts
    Given the Worker is logged into the system
    And the Employer has set the weekly shifts
    When the Worker requests to be assigned to the "Morning" shift
    Then the system should record the Worker's assignment request

  Scenario: Publish weekly shifts via Time and Mail
    Given the time has reached the weekly deadline for publishing shifts
    When the System publishes the weekly shifts
    Then the system should send a notification Mail to all Workers
    And the shift schedule status should change to "Published"