/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Choice;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Label;
import java.awt.List;
import java.awt.Panel;
import java.awt.ScrollPane;
import java.awt.TextArea;
import java.awt.TextField;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import models.AdminStaff;
import models.Department;
import models.Personnel;
import models.Teacher;
import services.DepartmentService;
import services.PersonnelDisplayService;

public class DepartmentViewerFrame extends Frame {
    private static final String DEFAULT_DEPT_CODE = "HR";

    private final DepartmentService departmentService;
    private final PersonnelDisplayService displayService;

    private final TextField firstNameField = new TextField(10);
    private final TextField lastNameField = new TextField(10);
    private final TextField empNumField = new TextField(8);
    private final Choice roleChoice = new Choice();

    private final TextField searchField = new TextField(20);

    private final List nameList = new List(18, false);
    private final TextArea infoArea = new TextArea(24, 70);

    private java.util.List<Personnel> displayedMembers = new ArrayList<>();

    public DepartmentViewerFrame(DepartmentService departmentService, PersonnelDisplayService displayService) {
        super("HRIS - HR Personnel Viewer");
        this.departmentService = departmentService;
        this.displayService = displayService;

        ensureHrDepartmentExists();

        setLayout(new BorderLayout(8, 8));

        // Top controls container (3 rows so no buttons get clipped)
        Panel topContainer = new Panel(new GridLayout(3, 1, 4, 4));

        // Row 1: Person fields
        Panel personFieldsPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        personFieldsPanel.add(new Label("Department: HR"));
        personFieldsPanel.add(new Label("First:"));
        personFieldsPanel.add(firstNameField);
        personFieldsPanel.add(new Label("Last:"));
        personFieldsPanel.add(lastNameField);
        personFieldsPanel.add(new Label("Emp #:"));
        personFieldsPanel.add(empNumField);
        roleChoice.add("Teacher");
        roleChoice.add("AdminStaff");
        personFieldsPanel.add(new Label("Role:"));
        personFieldsPanel.add(roleChoice);

        // Row 2: Add / Edit / Edit Full Info / Delete buttons
        Panel personActionsPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        Button addPersonBtn = new Button("Add Person");
        Button editPersonBtn = new Button("Edit Selected");
        Button editFullBtn = new Button("Edit Full Info");
        Button deletePersonBtn = new Button("Delete Selected");
        personActionsPanel.add(addPersonBtn);
        personActionsPanel.add(editPersonBtn);
        personActionsPanel.add(editFullBtn);
        personActionsPanel.add(deletePersonBtn);

        // Row 3: Search Personnel
        Panel searchPanel = new Panel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        searchPanel.add(new Label("Search (Name / Emp # / Role):"));
        searchPanel.add(searchField);
        Button searchBtn = new Button("Search");
        Button clearSearchBtn = new Button("Clear");
        searchPanel.add(searchBtn);
        searchPanel.add(clearSearchBtn);

        topContainer.add(personFieldsPanel);
        topContainer.add(personActionsPanel);
        topContainer.add(searchPanel);

        // Left panel: Name list for HR
        Panel listPanel = new Panel(new BorderLayout(4, 4));
        listPanel.add(new Label("Personnel in HR:"), BorderLayout.NORTH);
        listPanel.add(nameList, BorderLayout.CENTER);

        infoArea.setEditable(false);
        add(topContainer, BorderLayout.NORTH);
        add(listPanel, BorderLayout.WEST);
        add(infoArea, BorderLayout.CENTER);

        // Events
        addPersonBtn.addActionListener(e -> handleAddPerson());
        editPersonBtn.addActionListener(e -> handleEditPerson());
        editFullBtn.addActionListener(e -> handleEditFullInfo());
        deletePersonBtn.addActionListener(e -> handleDeletePerson());
        searchBtn.addActionListener(e -> handleSearch());
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            refreshDisplay();
        });
        nameList.addItemListener(e -> displaySelectedPerson());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        refreshDisplay();

        setSize(1020, 720);
        setLocationRelativeTo(null);
    }

    private void ensureHrDepartmentExists() {
        Department hr = findHrDepartment();
        if (hr == null) {
            departmentService.createDepartment(DEFAULT_DEPT_CODE, "Human Resources", "Default HR department");
        }
    }

    private Department findHrDepartment() {
        Department direct = departmentService.getDepartment(DEFAULT_DEPT_CODE);
        if (direct != null) {
            return direct;
        }
        for (Department d : departmentService.getAllDepartments()) {
            if ("HR".equalsIgnoreCase(d.getCode())
                    || (d.getName() != null && d.getName().toLowerCase().contains("human resources"))) {
                return d;
            }
        }
        return null;
    }

    private void handleAddPerson() {
        Department dept = findHrDepartment();
        if (dept == null) {
            infoArea.setText("HR department is not available.");
            return;
        }

        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();
        String empNum = empNumField.getText().trim();
        String role = roleChoice.getSelectedItem();

        if (first.isEmpty() || last.isEmpty()) {
            infoArea.setText("Please enter at least First Name and Last Name.");
            return;
        }
        if (empNum.isEmpty()) {
            empNum = "EMP-" + System.currentTimeMillis() % 10000;
        }

        String deptCode = dept.getCode();
        Personnel person = createPerson(first, last, empNum, deptCode, role);
        departmentService.assignPersonnel(deptCode, person);

        clearPersonFields();
        refreshDisplay();

        int lastIndex = nameList.getItemCount() - 1;
        if (lastIndex >= 0) {
            nameList.select(lastIndex);
            displaySelectedPerson();
        }
    }

    private void handleEditPerson() {
        int idx = nameList.getSelectedIndex();
        Department dept = findHrDepartment();
        if (dept == null || idx < 0 || idx >= displayedMembers.size()) {
            infoArea.setText("Please select a person from the list on the left to edit.");
            return;
        }

        Personnel oldPerson = displayedMembers.get(idx);
        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();
        String empNum = empNumField.getText().trim();
        String role = roleChoice.getSelectedItem();

        if (first.isEmpty() || last.isEmpty()) {
            infoArea.setText("Please enter updated First Name and Last Name in the boxes before clicking Edit Selected.");
            return;
        }
        if (empNum.isEmpty()) {
            empNum = oldPerson.getEmployeeNumber();
        }

        Personnel updated = createPerson(first, last, empNum, dept.getCode(), role);
        dept.replaceMember(oldPerson, updated);

        clearPersonFields();
        refreshDisplay();
        infoArea.setText("Updated record for " + updated.getFullName() + "!\n\n" + formatPersonnelReport(updated));
    }

    private void handleEditFullInfo() {
        int idx = nameList.getSelectedIndex();
        Department dept = findHrDepartment();
        if (dept == null || idx < 0 || idx >= displayedMembers.size()) {
            infoArea.setText("Please select a person from the list on the left before clicking Edit Full Info.");
            return;
        }

        Personnel target = displayedMembers.get(idx);
        EditPersonnelDialog dialog = new EditPersonnelDialog(this, target, dept.getCode());
        dialog.setVisible(true);

        Personnel updated = dialog.getSavedPersonnel();
        if (updated != null) {
            dept.replaceMember(target, updated);
            refreshDisplay();
            int newIdx = dept.getMembers().indexOf(updated);
            if (newIdx >= 0 && newIdx < nameList.getItemCount()) {
                nameList.select(newIdx);
            }
            infoArea.setText("Saved full info for " + updated.getFullName() + " (in memory)!\n\n"
                    + formatPersonnelReport(updated));
        }
    }

    private void handleDeletePerson() {
        int idx = nameList.getSelectedIndex();
        Department dept = findHrDepartment();
        if (dept == null || idx < 0 || idx >= displayedMembers.size()) {
            infoArea.setText("Please select a person from the list on the left to delete.");
            return;
        }

        Personnel toRemove = displayedMembers.get(idx);
        dept.removeMember(toRemove);

        clearPersonFields();
        refreshDisplay();
        infoArea.setText("Deleted record (in memory): " + toRemove.getFullName() + " (" + toRemove.getEmployeeNumber() + ")");
    }

    private void handleSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            refreshDisplay();
            return;
        }

        nameList.removeAll();
        displayedMembers = new ArrayList<>();

        Department dept = findHrDepartment();
        if (dept == null) {
            infoArea.setText("HR department not found.");
            return;
        }

        for (Personnel p : dept.getMembers()) {
            String fullName = p.getFullName() != null ? p.getFullName().toLowerCase() : "";
            String empNum = p.getEmployeeNumber() != null ? p.getEmployeeNumber().toLowerCase() : "";
            String pos = p.getPosition() != null ? p.getPosition().toLowerCase() : "";

            if (fullName.contains(query) || empNum.contains(query) || pos.contains(query)) {
                displayedMembers.add(p);
                nameList.add(p.getFullName() + " (" + p.getEmployeeNumber() + ")");
            }
        }

        if (displayedMembers.isEmpty()) {
            infoArea.setText("No personnel found matching: \"" + searchField.getText().trim() + "\"");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Search Results for \"").append(searchField.getText().trim()).append("\" (")
              .append(displayedMembers.size()).append(" found)\n\n");
            for (Personnel p : displayedMembers) {
                sb.append(formatPersonnelReport(p)).append("\n");
            }
            infoArea.setText(sb.toString());
        }
    }

    private Personnel createPerson(String first, String last, String empNum, String deptCode, String role) {
        if ("Teacher".equals(role)) {
            return new Teacher(first, last, empNum, deptCode, "General Subject", 15);
        }
        return new AdminStaff(first, last, empNum, deptCode, "Main Office", "8:00 AM - 5:00 PM");
    }

    private void clearPersonFields() {
        firstNameField.setText("");
        lastNameField.setText("");
        empNumField.setText("");
    }

    private void refreshDisplay() {
        nameList.removeAll();
        displayedMembers = new ArrayList<>();

        Department dept = findHrDepartment();
        if (dept == null) {
            infoArea.setText("HR department not found.");
            return;
        }

        displayedMembers = new ArrayList<>(dept.getMembers());
        for (Personnel p : displayedMembers) {
            nameList.add(p.getFullName() + " (" + p.getEmployeeNumber() + ")");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Department: ").append(dept.getCode()).append(" - ").append(dept.getName()).append("\n");
        sb.append("Notes: ").append(dept.getDescription() != null ? dept.getDescription() : "N/A").append("\n");
        sb.append("Members: ").append(displayedMembers.size()).append("\n\n");

        if (displayedMembers.isEmpty()) {
            sb.append("(No personnel assigned yet)\n");
        } else {
            for (Personnel p : displayedMembers) {
                sb.append(formatPersonnelReport(p)).append("\n");
            }
        }
        infoArea.setText(sb.toString());
    }

    private void displaySelectedPerson() {
        int idx = nameList.getSelectedIndex();
        if (idx < 0 || idx >= displayedMembers.size()) {
            return;
        }
        Personnel selected = displayedMembers.get(idx);

        firstNameField.setText(selected.getFirstName() != null ? selected.getFirstName() : "");
        lastNameField.setText(selected.getLastName() != null ? selected.getLastName() : "");
        empNumField.setText(selected.getEmployeeNumber() != null ? selected.getEmployeeNumber() : "");
        roleChoice.select(selected instanceof AdminStaff ? "AdminStaff" : "Teacher");

        Department dept = findHrDepartment();

        StringBuilder sb = new StringBuilder();
        if (dept != null) {
            sb.append("Department: ").append(dept.getCode()).append(" - ").append(dept.getName()).append("\n");
            sb.append("Selected Member: ").append(idx + 1).append(" of ").append(displayedMembers.size()).append("\n\n");
        }
        sb.append(formatPersonnelReport(selected));
        infoArea.setText(sb.toString());
    }

    private String formatPersonnelReport(Personnel p) {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("          PERSONNEL INFORMATION\n");
        sb.append("==========================================\n\n");

        sb.append("PERSONAL INFORMATION\n");
        sb.append("------------------------------------------\n");
        sb.append("Full Name: ").append(p.getFullName()).append("\n");
        sb.append("First Name: ").append(p.getFirstName()).append("\n");
        sb.append("Middle Name: ").append(p.getMiddleName()).append("\n");
        sb.append("Last Name: ").append(p.getLastName()).append("\n");
        sb.append("Prefix: ").append(p.getPrefix()).append("\n");
        sb.append("Suffix: ").append(p.getSuffix()).append("\n");
        sb.append("Sex: ").append(p.getSex()).append("\n");
        sb.append("Birth Date: ").append(p.getBirthDate()).append("\n");
        sb.append("Civil Status: ").append(p.getCivilStatus()).append("\n\n");

        sb.append("CONTACT INFORMATION\n");
        sb.append("------------------------------------------\n");
        sb.append("Email: ").append(p.getEmail()).append("\n");
        sb.append("Primary Contact: ").append(p.getPrimaryContactNumber()).append("\n");
        sb.append("Secondary Contact: ").append(p.getSecondaryContactNumber()).append("\n");
        sb.append("Address 1: ").append(p.getAddress1()).append("\n");
        sb.append("Address 2: ").append(p.getAddress2()).append("\n");
        sb.append("City/Municipality: ").append(p.getCityMunicipality()).append("\n\n");

        sb.append("EMPLOYMENT INFORMATION\n");
        sb.append("------------------------------------------\n");
        sb.append("Employee Number: ").append(p.getEmployeeNumber()).append("\n");
        sb.append("Position: ").append(p.getPosition()).append("\n");
        sb.append("Department: ").append(p.getDepartment()).append("\n");
        sb.append("Hire Date: ").append(p.getHireDate()).append("\n");
        sb.append("Employment Status: ").append(p.getEmploymentStatus()).append("\n");
        if (p instanceof Teacher t) {
            sb.append("Role Summary: ").append(t.getRoleSummary()).append("\n");
        } else if (p instanceof AdminStaff a) {
            sb.append("Role Summary: ").append(a.getRoleSummary()).append("\n");
        }
        sb.append("\n");

        sb.append("GOVERNMENT IDENTIFICATION\n");
        sb.append("------------------------------------------\n");
        sb.append("SSS Number: ").append(p.getSssNumber()).append("\n");
        sb.append("TIN Number: ").append(p.getTinNumber()).append("\n");
        sb.append("PhilHealth Number: ").append(p.getPhilHealthNumber()).append("\n");
        sb.append("Pag-IBIG Number: ").append(p.getPagibigNumber()).append("\n");
        sb.append("Government ID: ").append(p.getGovernmentIdNumber()).append("\n\n");

        sb.append("EMERGENCY CONTACT\n");
        sb.append("------------------------------------------\n");
        sb.append("Contact Name: ").append(p.getEmergencyContactName()).append("\n");
        sb.append("Relationship: ").append(p.getEmergencyContactRelationship()).append("\n");
        sb.append("Contact Number: ").append(p.getEmergencyContactNumber()).append("\n\n");

        sb.append("EMPLOYEE STATUS\n");
        sb.append("------------------------------------------\n");
        sb.append("Active: Yes\n");
        sb.append("Last Active Date: ").append(p.getLastActiveDate()).append("\n\n");

        sb.append("ADDITIONAL INFORMATION\n");
        sb.append("------------------------------------------\n");
        sb.append("Notes: ").append(p.getNotes()).append("\n");
        sb.append("==========================================\n");
        return sb.toString();
    }

    private static class EditPersonnelDialog extends Dialog {
        private Personnel savedPersonnel;

        private final TextField firstField;
        private final TextField middleField;
        private final TextField lastField;
        private final TextField prefixField;
        private final TextField suffixField;
        private final TextField sexField;
        private final TextField civilStatusField;

        private final TextField emailField;
        private final TextField primaryContactField;
        private final TextField secondaryContactField;
        private final TextField address1Field;
        private final TextField address2Field;
        private final TextField cityField;

        private final TextField empNumField;
        private final TextField positionField;
        private final TextField statusField;

        private final TextField sssField;
        private final TextField tinField;
        private final TextField philHealthField;
        private final TextField pagibigField;
        private final TextField govIdField;

        private final TextField emergNameField;
        private final TextField emergRelField;
        private final TextField emergNumField;

        private final TextField notesField;
        private final TextField subjectOrOfficeField;
        private final TextField loadOrScheduleField;
        private final Label statusMessage = new Label(" ");

        EditPersonnelDialog(Frame owner, Personnel source, String deptCode) {
            super(owner, "Edit Full Personnel Info", true);
            setLayout(new BorderLayout(8, 8));

            firstField = new TextField(safe(source.getFirstName()), 22);
            middleField = new TextField(safe(source.getMiddleName()), 22);
            lastField = new TextField(safe(source.getLastName()), 22);
            prefixField = new TextField(safe(source.getPrefix()), 22);
            suffixField = new TextField(safe(source.getSuffix()), 22);
            sexField = new TextField(safe(source.getSex()), 22);
            civilStatusField = new TextField(safe(source.getCivilStatus()), 22);

            emailField = new TextField(safe(source.getEmail()), 22);
            primaryContactField = new TextField(safe(source.getPrimaryContactNumber()), 22);
            secondaryContactField = new TextField(safe(source.getSecondaryContactNumber()), 22);
            address1Field = new TextField(safe(source.getAddress1()), 22);
            address2Field = new TextField(safe(source.getAddress2()), 22);
            cityField = new TextField(safe(source.getCityMunicipality()), 22);

            empNumField = new TextField(safe(source.getEmployeeNumber()), 22);
            positionField = new TextField(safe(source.getPosition()), 22);
            statusField = new TextField(safe(source.getEmploymentStatus()), 22);

            sssField = new TextField(safe(source.getSssNumber()), 22);
            tinField = new TextField(safe(source.getTinNumber()), 22);
            philHealthField = new TextField(safe(source.getPhilHealthNumber()), 22);
            pagibigField = new TextField(safe(source.getPagibigNumber()), 22);
            govIdField = new TextField(safe(source.getGovernmentIdNumber()), 22);

            emergNameField = new TextField(safe(source.getEmergencyContactName()), 22);
            emergRelField = new TextField(safe(source.getEmergencyContactRelationship()), 22);
            emergNumField = new TextField(safe(source.getEmergencyContactNumber()), 22);

            notesField = new TextField(safe(source.getNotes()), 22);

            boolean isTeacher = source instanceof Teacher;
            String roleHint1 = isTeacher ? "Primary Subject:" : "Assigned Office:";
            String roleHint2 = isTeacher ? "Teaching Load (int):" : "Work Schedule:";

            String val1 = "";
            String val2 = "";
            if (source instanceof Teacher t) {
                val1 = safe(t.getPrimarySubject());
                val2 = String.valueOf(t.getTeachingLoadUnits());
            } else if (source instanceof AdminStaff a) {
                val1 = safe(readStringField(a, "assignedOffice", "office", "departmentWing"));
                val2 = safe(readStringField(a, "workSchedule", "schedule", "shift"));
            }
            subjectOrOfficeField = new TextField(val1, 22);
            loadOrScheduleField = new TextField(val2, 22);

            Panel formPanel = new Panel(new GridLayout(0, 2, 6, 4));
            addRow(formPanel, "First Name:", firstField);
            addRow(formPanel, "Middle Name:", middleField);
            addRow(formPanel, "Last Name:", lastField);
            addRow(formPanel, "Prefix:", prefixField);
            addRow(formPanel, "Suffix:", suffixField);
            addRow(formPanel, "Sex:", sexField);
            addRow(formPanel, "Civil Status:", civilStatusField);
            addRow(formPanel, "Email:", emailField);
            addRow(formPanel, "Primary Contact:", primaryContactField);
            addRow(formPanel, "Secondary Contact:", secondaryContactField);
            addRow(formPanel, "Address 1:", address1Field);
            addRow(formPanel, "Address 2:", address2Field);
            addRow(formPanel, "City / Municipality:", cityField);
            addRow(formPanel, "Employee Number:", empNumField);
            addRow(formPanel, "Position:", positionField);
            addRow(formPanel, "Employment Status:", statusField);
            addRow(formPanel, "SSS Number:", sssField);
            addRow(formPanel, "TIN Number:", tinField);
            addRow(formPanel, "PhilHealth Number:", philHealthField);
            addRow(formPanel, "Pag-IBIG Number:", pagibigField);
            addRow(formPanel, "Government ID:", govIdField);
            addRow(formPanel, "Emergency Contact:", emergNameField);
            addRow(formPanel, "Relationship:", emergRelField);
            addRow(formPanel, "Emergency Number:", emergNumField);
            addRow(formPanel, "Notes:", notesField);
            addRow(formPanel, roleHint1, subjectOrOfficeField);
            addRow(formPanel, roleHint2, loadOrScheduleField);

            ScrollPane scrollPane = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
            scrollPane.add(formPanel);
            add(scrollPane, BorderLayout.CENTER);

            Panel bottomPanel = new Panel(new BorderLayout(4, 4));
            bottomPanel.add(statusMessage, BorderLayout.NORTH);

            Panel buttons = new Panel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
            Button saveBtn = new Button("Save Changes");
            Button cancelBtn = new Button("Cancel");
            buttons.add(saveBtn);
            buttons.add(cancelBtn);
            bottomPanel.add(buttons, BorderLayout.SOUTH);
            add(bottomPanel, BorderLayout.SOUTH);

            saveBtn.addActionListener(e -> {
                String first = firstField.getText().trim();
                String last = lastField.getText().trim();
                if (first.isEmpty() || last.isEmpty()) {
                    statusMessage.setText("First Name and Last Name are required.");
                    return;
                }

                LocalDate birthDate = source.getBirthDate() != null ? source.getBirthDate() : LocalDate.of(1990, 1, 1);
                LocalDate hireDate = source.getHireDate() != null ? source.getHireDate() : LocalDate.now();
                LocalDate lastActive = source.getLastActiveDate();

                String empNum = empNumField.getText().trim().isEmpty()
                        ? safe(source.getEmployeeNumber()) : empNumField.getText().trim();
                String pos = positionField.getText().trim().isEmpty()
                        ? (isTeacher ? "Teacher" : "Admin Staff") : positionField.getText().trim();

                if (isTeacher) {
                    int load = 15;
                    try {
                        load = Integer.parseInt(loadOrScheduleField.getText().trim());
                    } catch (NumberFormatException ignored) {
                        statusMessage.setText("Teaching Load must be a whole number; kept 15.");
                    }
                    savedPersonnel = new Teacher(
                            first, last, emptyToNull(middleField.getText()),
                            emptyToNull(prefixField.getText()), emptyToNull(suffixField.getText()),
                            safe(sexField.getText()), birthDate, safe(civilStatusField.getText()),
                            emptyToNull(emailField.getText()), safe(primaryContactField.getText()),
                            emptyToNull(secondaryContactField.getText()), safe(address1Field.getText()),
                            emptyToNull(address2Field.getText()), safe(cityField.getText()),
                            empNum, pos, deptCode, hireDate, safe(statusField.getText()),
                            emptyToNull(sssField.getText()), emptyToNull(tinField.getText()),
                            emptyToNull(philHealthField.getText()), emptyToNull(pagibigField.getText()),
                            emptyToNull(govIdField.getText()), emptyToNull(emergNameField.getText()),
                            emptyToNull(emergRelField.getText()), emptyToNull(emergNumField.getText()),
                            true, lastActive, emptyToNull(notesField.getText()),
                            safe(subjectOrOfficeField.getText()), load
                    );
                } else {
                    AdminStaff updatedAdmin = new AdminStaff(
                            first, last, empNum, deptCode,
                            safe(subjectOrOfficeField.getText()),
                            safe(loadOrScheduleField.getText())
                    );
                    applyCommonFields(updatedAdmin, source, hireDate, lastActive, pos);
                    savedPersonnel = updatedAdmin;
                }
                dispose();
            });

            cancelBtn.addActionListener(e -> {
                savedPersonnel = null;
                dispose();
            });

            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    savedPersonnel = null;
                    dispose();
                }
            });

            setSize(520, 620);
            setLocationRelativeTo(owner);
        }

        private void applyCommonFields(Personnel target, Personnel source, LocalDate hireDate,
                                         LocalDate lastActive, String pos) {
            setFieldIfExists(target, "middleName", emptyToNull(middleField.getText()));
            setFieldIfExists(target, "prefix", emptyToNull(prefixField.getText()));
            setFieldIfExists(target, "suffix", emptyToNull(suffixField.getText()));
            setFieldIfExists(target, "sex", safe(sexField.getText()));
            setFieldIfExists(target, "birthDate", source.getBirthDate());
            setFieldIfExists(target, "civilStatus", safe(civilStatusField.getText()));
            setFieldIfExists(target, "email", emptyToNull(emailField.getText()));
            setFieldIfExists(target, "primaryContactNumber", safe(primaryContactField.getText()));
            setFieldIfExists(target, "secondaryContactNumber", emptyToNull(secondaryContactField.getText()));
            setFieldIfExists(target, "address1", safe(address1Field.getText()));
            setFieldIfExists(target, "address2", emptyToNull(address2Field.getText()));
            setFieldIfExists(target, "cityMunicipality", safe(cityField.getText()));
            setFieldIfExists(target, "position", pos);
            setFieldIfExists(target, "hireDate", hireDate);
            setFieldIfExists(target, "employmentStatus", safe(statusField.getText()));
            setFieldIfExists(target, "sssNumber", emptyToNull(sssField.getText()));
            setFieldIfExists(target, "tinNumber", emptyToNull(tinField.getText()));
            setFieldIfExists(target, "philHealthNumber", emptyToNull(philHealthField.getText()));
            setFieldIfExists(target, "pagibigNumber", emptyToNull(pagibigField.getText()));
            setFieldIfExists(target, "governmentIdNumber", emptyToNull(govIdField.getText()));
            setFieldIfExists(target, "emergencyContactName", emptyToNull(emergNameField.getText()));
            setFieldIfExists(target, "emergencyContactRelationship", emptyToNull(emergRelField.getText()));
            setFieldIfExists(target, "emergencyContactNumber", emptyToNull(emergNumField.getText()));
            setFieldIfExists(target, "lastActiveDate", lastActive);
            setFieldIfExists(target, "notes", emptyToNull(notesField.getText()));
        }

        private static void setFieldIfExists(Object target, String fieldName, Object value) {
            Class<?> cls = target.getClass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                } catch (ReflectiveOperationException ignored) {
                    return;
                }
            }
        }

        private static String readStringField(Object target, String... names) {
            for (String name : names) {
                Class<?> cls = target.getClass();
                while (cls != null) {
                    try {
                        Field f = cls.getDeclaredField(name);
                        f.setAccessible(true);
                        Object val = f.get(target);
                        if (val != null) {
                            return val.toString();
                        }
                        break;
                    } catch (NoSuchFieldException ignored) {
                        cls = cls.getSuperclass();
                    } catch (ReflectiveOperationException ignored) {
                        break;
                    }
                }
            }
            return "";
        }

        private static void addRow(Panel panel, String label, TextField field) {
            panel.add(new Label(label));
            panel.add(field);
        }

        private static String safe(String s) {
            return s != null ? s : "";
        }

        private static String emptyToNull(String s) {
            String trimmed = s != null ? s.trim() : "";
            return trimmed.isEmpty() ? null : trimmed;
        }

        Personnel getSavedPersonnel() {
            return savedPersonnel;
        }
    }
}