/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import dao.PersonnelDAO;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import models.Department;
import models.Personnel;

public class DepartmentService {
    private final Map<String, Department> departments = new LinkedHashMap<>();
    private final PersonnelDAO personnelDAO;

    public DepartmentService(PersonnelDAO personnelDAO) {
        this.personnelDAO = personnelDAO;
        createDepartment("GEN", "General", "Default department for existing personnel");
    }

    public Department createDepartment(String code, String name, String description) {
        Department dept = new Department(code, name, description);
        departments.put(dept.getCode(), dept);
        return dept;
    }

    public List<Department> getAllDepartments() {
        return new ArrayList<>(departments.values());
    }

    public Department getDepartment(String code) {
        if (code == null) {
            return null;
        }
        return departments.get(code.trim().toUpperCase());
    }

    public void assignPersonnel(String deptCode, Personnel person) {
        Department dept = getDepartment(deptCode);
        if (dept != null && person != null) {
            dept.addMember(person);
        }
    }

    public List<Personnel> loadPersonnelReadOnly() {
        if (personnelDAO == null) {
            return List.of();
        }
        // TODO: Replace with your DAO's actual read method, e.g. personnelDAO.getAllPersonnel()
        return List.of();
    }
}
