package com.semiramis.model;
import com.semiramis.exception.ValidationException;
import java.math.BigDecimal;
public class Employee extends Person {
    public static final String CASHIER = "Cashier";
    public static final String GOLDSMITH = "Goldsmith";
    public static final String SALES_CONSULTANT = "Sales Consultant";
    public static final String MANAGER = "Manager";
    public static final String[] ROLES = { CASHIER, GOLDSMITH, SALES_CONSULTANT, MANAGER };

    private final String ssn;
    private final String role;
    private BigDecimal salary;
    private Employee supervisor;

    public Employee(int id, String first, String last, String ssn, String role, BigDecimal salary, Employee supervisor) {
        super(id, first, last);
        this.ssn = requireText(ssn, "SSN");
        this.role = checkRole(role);
        setSalary(salary);
        this.supervisor = supervisor;
    }

    public static String checkRole(String s) {
        if (s == null) throw new ValidationException("Role is required");
        for (String r : ROLES) {
            if (r.equalsIgnoreCase(s.trim())) return r;
        }
        throw new ValidationException("Unknown role: " + s);
    }

    public void setSalary(BigDecimal salary) {
        if (salary == null) {
            throw new ValidationException("Salary is required");
        }
        if (salary.signum() < 0) {
            throw new ValidationException("Salary cannot be negative");
        }
        this.salary = salary;
    }

    public String getSsn() { return ssn; }
    public String getRole() { return role; }
    public BigDecimal getSalary() { return salary; }
    public Employee getSupervisor() { return supervisor; }
    public boolean canCraft() { return role.equals(GOLDSMITH); }

    /** Recursion: بترجع كام مدير فوق الموظف دا. */
    public int levelsFromTop() {
        if (supervisor == null) return 0;                 // base case
        return 1 + supervisor.levelsFromTop();            // recursive case
    }

    /** Recursion: بترجع اسماء المديرين اللي فوق الموظف دا */
    public String chainOfCommand() {
        if (supervisor == null) return getFullName(); // baseCase
        return getFullName() + " > " + supervisor.chainOfCommand();  // recursive case
    }

    @Override
    public String describe() {
        return role + (supervisor == null ? " (no supervisor)" : ", reports to " + supervisor.getFullName());
    }
}
