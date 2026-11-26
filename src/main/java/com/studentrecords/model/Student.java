package com.studentrecords.model;

public class Student {
    private int id;
    private String rollNumber, name, gender, dateOfBirth, email, phone, address, course, department;

    public Student(int id, String rollNumber, String name, String gender, String dateOfBirth,
            String email, String phone, String address, String course, String department) {
        this.id = id;
        this.rollNumber = rollNumber;
        this.name = name;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.course = course;
        this.department = department;
    }

    public int getId() {
        return id;
    }

    public void setId(int v) {
        id = v;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getName() {
        return name;
    }

    public String getGender() {
        return gender;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getCourse() {
        return course;
    }

    public String getDepartment() {
        return department;
    }
}
