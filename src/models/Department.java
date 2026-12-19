/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Department {
    private final String code;
    private String name;
    private String description;
    private final List<Personnel> members = new ArrayList<>();

    public Department(String code, String name, String description) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Department code cannot be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Department name cannot be blank.");
        }
        this.code = code.trim().toUpperCase();
        setName(name);
        setDescription(description);
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Department name cannot be blank.");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public void addMember(Personnel person) {
        Personnel safePerson = Objects.requireNonNull(person, "Personnel cannot be null.");
        if (!members.contains(safePerson)) {
            members.add(safePerson);
        }
    }

    public List<Personnel> getMembers() {
        return Collections.unmodifiableList(members);
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
    public void replaceMember(Personnel oldPerson, Personnel newPerson) {
        int index = members.indexOf(oldPerson);
        if (index >= 0) {
            members.set(index, newPerson);
        }
    }

    public void removeMember(Personnel person) {
        members.remove(person);
    }
}
