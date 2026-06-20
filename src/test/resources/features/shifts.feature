Feature: Smart Shift Management System

  Scenario: Setting weekly shifts
    Given the Employer is logged into the system
    When the Employer creates the shift schedule for the upcoming week
    Then the shifts should be saved in the system as "Pending Publish"

  Scenario: Assigning to shifts
    Given the Employee is logged into the system
    And the Employer has set the weekly shifts
    When the Employee requests to be assigned to the "Morning" shift
    Then the system should record the Employee's assignment request

  Scenario: Alternate Flow - Worker cannot request an already assigned shift
    Given the Employer has set the weekly shifts
    And another Employee "Bob Jones" is already assigned to the "Morning" shift
    And the Employee is logged into the system
    When the Employee requests to be assigned to the "Morning" shift
    Then the system should reject the assignment and keep "Bob Jones" on the shift

  Scenario: Alternate Flow - Shift Swap requires Employer approval
    Given the Employer has set the weekly shifts
    And another Employee "Bob Jones" is already assigned to the "Morning" shift
    When "Bob Jones" requests to swap his "Morning" shift with "Alice Smith"
    Then the shift swap status should be pending approval
    When the Employer approves the shift swap
    Then the system should update the shift assignment to "Alice Smith"

  Scenario: Employer assigns workers based on their submitted preferences
    Given the Employer has set the weekly shifts
    And a Employee "Charlie Brown" has submitted a preference for the "Morning" shift
    When the Employer processes assignments based on submitted preferences
    Then "Charlie Brown" should be automatically assigned to the "Morning" shift

  Scenario: Alternate Flow - Employer covers empty shift when no workers are available
    Given the Employer has set the weekly shifts
    And the "Morning" shift is currently unassigned
    When the Employer checks for available Employees and finds none
    And the Employer assigns themselves to the shift as backup
    Then the system should record the Employer as the assigned Employee for that shift

  Scenario: Publish weekly shifts via Time and Mail
    Given the time has reached the weekly deadline for publishing shifts
    When the System publishes the weekly shifts
    Then the system should send a notification Mail to all Employees
    And the shift schedule status should change to "Published"