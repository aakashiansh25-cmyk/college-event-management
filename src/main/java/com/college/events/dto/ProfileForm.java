package com.college.events.dto;

import com.college.events.entity.User;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileForm {

    @NotBlank(message = "Name is required")
    @Size(max = 100)
    private String name;

    @Size(max = 50)
    private String department;

    @Min(value = 1, message = "Year must be 1–4")
    @Max(value = 4, message = "Year must be 1–4")
    private Integer year;

    public static ProfileForm from(User u) {
        ProfileForm f = new ProfileForm();
        f.setName(u.getName());
        f.setDepartment(u.getDepartment());
        f.setYear(u.getYear());
        return f;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
}
