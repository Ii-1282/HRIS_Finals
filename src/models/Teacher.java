/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.time.LocalDate;

public class Teacher extends Personnel {
    private final String primarySubject;
    private final int teachingLoadUnits;

    public Teacher(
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
        String primarySubject,
        int teachingLoadUnits
    ) {
        super(
            firstName, lastName, middleName, suffix, prefix, sex, birthDate, civilStatus,
            email, primaryContactNumber, secondaryContactNumber, address1, address2, cityMunicipality,
            employeeNumber, position, department, hireDate, employmentStatus,
            sssNumber, tinNumber, philHealthNumber, pagibigNumber, governmentIdNumber,
            emergencyContactName, emergencyContactRelationship, emergencyContactNumber,
            isActive, lastActiveDate, notes
        );
        this.primarySubject = primarySubject;
        this.teachingLoadUnits = teachingLoadUnits;
    }

    public Teacher(
        String firstName,
        String lastName,
        String employeeNumber,
        String department,
        String primarySubject,
        int teachingLoadUnits
    ) {
        this(
            firstName, lastName, null, null, null, "N/A",
            LocalDate.of(1990, 1, 1), "Single", null, "000-000-0000", null,
            "N/A", null, "N/A",
            employeeNumber, "Teacher", department, LocalDate.now(), "Full-time",
            null, null, null, null, null,
            null, null, null,
            true, null, null,
            primarySubject, teachingLoadUnits
        );
    }

    public String getPrimarySubject() {
        return primarySubject;
    }

    public int getTeachingLoadUnits() {
        return teachingLoadUnits;
    }

    public String getRoleSummary() {
        return "Teacher | Subject: " + primarySubject + " | Load: " + teachingLoadUnits + " units";
    }

    @Override
    public void displayInformation() {
        super.displayInformation();
        System.out.println("Role Summary: " + getRoleSummary());
    }
}