package com.semiramis.model;
import com.semiramis.exception.ValidationException;
public class Customer extends Person {
    public static final String TOURIST = "International Tourist";
    public static final String LOCAL = "Local";
    public static final String VIP = "VIP";
    public static final String[] TYPES = { TOURIST, LOCAL, VIP };

    private final String type;
    private final String nationality;
    private final String passportNo;
    private final String nationalId;

    public Customer(int id, String first, String last, String type, String nationality, String passportNo, String nationalId) {
        super(id, first, last);
        this.type = checkType(type);
        if (this.type.equals(TOURIST) && (passportNo == null || passportNo.isBlank()))
            throw new ValidationException("International tourists need a passport number (tax-free certification)");
        this.nationality = nationality;
        this.passportNo = passportNo;
        this.nationalId = nationalId;
    }

   /*بترجع القيمة الصح لل ROLE  */
    public static String checkType(String s) {
        if (s == null) throw new ValidationException("Customer type is required");
        for (String t : TYPES) {
            if (t.equalsIgnoreCase(s.trim())) return t;
        }
        throw new ValidationException("Unknown customer type: " + s);
    }

    public String getType() { return type; }
    public String getNationality() { return nationality; }
    public String getPassportNo() { return passportNo; }
    public String getNationalId() { return nationalId; }
    public boolean isVip() { return type.equals(VIP); }

    @Override public String describe() { return type + (nationality == null ? "" : " - " + nationality); }
}
