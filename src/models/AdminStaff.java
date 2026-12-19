/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.time.LocalDate;

public class AdminStaff extends Personnel {
    private final String officeAssignment;
    private final String shiftSchedule;

    public AdminStaff(
        String firstName,
        String lastName,
        String middleName,
        String suffix,
        String prefix,
        String sex,
        LocalDate birthDate,
        String civilStatus,
        String email,
        String primaryContactNumber,
        String secondaryContactNumber,
        String address1,
        String address2,
        String cityMunicipality,
        String employeeNumber,
        String position,
        String department,
        LocalDate hireDate,
        String employmentStatus,
        String sssNumber,
        String tinNumber,
        String philHealthNumber,
        String pagibigNumber,
        String governmentIdNumber,
        String emergencyContactName,
        String emergencyContactRelationship,
        String emergencyContactNumber,
        boolean isActive,
        LocalDate lastActiveDate,
        String notes,
        String officeAssignment,
        String shiftSchedule
    ) {
        super(
            firstName, lastName, middleName, suffix, prefix, sex, birthDate, civilStatus,
            email, primaryContactNumber, secondaryContactNumber, address1, address2, cityMunicipality,
            employeeNumber, position, department, hireDate, employmentStatus,
            sssNumber, tinNumber, philHealthNumber, pagibigNumber, governmentIdNumber,
            emergencyContactName, emergencyContactRelationship, emergencyContactNumber,
            isActive, lastActiveDate, notes
        );
        this.officeAssignment = officeAssignment;
        this.shiftSchedule = shiftSchedule;
    }

    public AdminStaff(
        String firstName,
        String lastName,
        String employeeNumber,
        String department,
        String officeAssignment,
        String shiftSchedule
    ) {
        this(
            firstName, lastName, null, null, null, "N/A",
            LocalDate.of(1990, 1, 1), "Single", null, "000-000-0000", null,
            "N/A", null, "N/A",
            employeeNumber, "Admin Staff", department, LocalDate.now(), "Full-time",
            null, null, null, null, null,
            null, null, null,
            true, null, null,
            officeAssignment, shiftSchedule
        );
    }

    public String getOfficeAssignment() {
        return officeAssignment;
    }

    public String getShiftSchedule() {
        return shiftSchedule;
    }

    public String getRoleSummary() {
        return "Admin Staff | Office: " + officeAssignment + " | Shift: " + shiftSchedule;
    }

    @Override
    public void displayInformation() {
        super.displayInformation();
        System.out.println("Role Summary: " + getRoleSummary());
    }
}
