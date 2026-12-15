package com.semiramis.model;
import com.semiramis.exception.ValidationException;
import java.util.ArrayList;
public abstract class Person {
    private final int id;
    private String firstName;
    private String lastName;
    private final ArrayList<String> phones = new ArrayList<>();   // multi-valued attribute

    protected Person(int id, String firstName, String lastName) {
        this.id = id;
        setFirstName(firstName);
        setLastName(lastName);
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getFullName() { return firstName + " " + lastName; }          // composite c_name / e_name
    public ArrayList<String> getPhones() { return new ArrayList<>(phones); }

    public void setFirstName(String v) { this.firstName = requireText(v, "First name"); }
    public void setLastName(String v) { this.lastName = requireText(v, "Last name"); }

    public void addPhone(String phone) {
        if (phone == null)
            throw new ValidationException("Phone number is required");
        if (!phone.matches("\\+?[0-9]{7,15}"))
            throw new ValidationException("Invalid phone number: " + phone);
        if (!phones.contains(phone)) phones.add(phone);
    }
    public abstract String describe();

    protected static String requireText(String v, String field) {
        if (v == null || v.isBlank()) throw new ValidationException(field + " is required");
        return v.trim();
    }

    @Override public String toString() { return getFullName(); }
}
