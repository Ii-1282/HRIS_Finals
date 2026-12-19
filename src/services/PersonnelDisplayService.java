/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import java.util.List;
import models.AdminStaff;
import models.Department;
import models.Personnel;
import models.Teacher;

public class PersonnelDisplayService {

    public String formatPersonnelInfo(Personnel person, Department department) {
        if (person == null) {
            return "No personnel record selected.";
        }

        String deptLabel = (department != null) ? department.toString() : "Unassigned";
        String roleDetails;

        if (person instanceof Teacher teacher) {
            roleDetails = teacher.getRoleSummary();
        } else if (person instanceof AdminStaff staff) {
            roleDetails = staff.getRoleSummary();
        } else {
            roleDetails = "General Personnel";
        }

        return String.join(System.lineSeparator(),
                "=== Personnel Profile ===",
                "Department : " + deptLabel,
                "Role Info  : " + roleDetails,
                "Record     : " + person.toString()
        );
    }

    public String formatDepartmentRoster(Department department) {
        if (department == null) {
            return "No department selected.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Department: ").append(department).append(System.lineSeparator());
        if (!department.getDescription().isBlank()) {
            sb.append("Notes: ").append(department.getDescription()).append(System.lineSeparator());
        }
        sb.append("Members: ").append(department.getMembers().size()).append(System.lineSeparator());
        sb.append("----------------------------------------").append(System.lineSeparator());

        List<Personnel> members = department.getMembers();
        if (members.isEmpty()) {
            sb.append("(No personnel assigned yet)");
            return sb.toString();
        }

        for (Personnel p : members) {
            sb.append(formatPersonnelInfo(p, department))
              .append(System.lineSeparator())
              .append(System.lineSeparator());
        }
        return sb.toString();
    }
}
