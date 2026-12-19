package app;

import dao.PersonnelDAO;
import models.AdminStaff;
import models.Personnel;
import models.Teacher;
import services.DepartmentService;
import services.PersonnelDisplayService;
import ui.DepartmentViewerFrame;

public class Main {
    public static void main(String[] args) {
        PersonnelDAO personnelDAO = new PersonnelDAO();
        DepartmentService departmentService = new DepartmentService(personnelDAO);
        PersonnelDisplayService displayService = new PersonnelDisplayService();

        // Single HR department
        departmentService.createDepartment("HR", "Human Resources", "Central HR personnel directory");

        // 5 sample personnel pre-loaded into HR
        Personnel p1 = new Teacher(
                "Maria", "Santos", "EMP-101", "HR",
                "HR Training & Onboarding", 12
        );
        Personnel p2 = new AdminStaff(
                "Juan", "Dela Cruz", "EMP-102", "HR",
                "HR Records Room", "8:00 AM - 5:00 PM"
        );
        Personnel p3 = new AdminStaff(
                "Elena", "Bautista", "EMP-103", "HR",
                "Benefits & Payroll Desk", "8:00 AM - 5:00 PM"
        );
        Personnel p4 = new Teacher(
                "Rafael", "Mendoza", "EMP-104", "HR",
                "Compliance & Policy Workshops", 9
        );
        Personnel p5 = new AdminStaff(
                "Camille", "Reyes", "EMP-105", "HR",
                "Recruitment & Front Desk", "9:00 AM - 6:00 PM"
        );

        departmentService.assignPersonnel("HR", p1);
        departmentService.assignPersonnel("HR", p2);
        departmentService.assignPersonnel("HR", p3);
        departmentService.assignPersonnel("HR", p4);
        departmentService.assignPersonnel("HR", p5);

        java.awt.EventQueue.invokeLater(() -> {
            DepartmentViewerFrame frame = new DepartmentViewerFrame(departmentService, displayService);
            frame.setVisible(true);
        });
    }
}