package com.semiramis.model;

import com.semiramis.exception.ValidationException;
import java.time.LocalDate;

/** An organized tour-group visit. The agency is optional (independent groups exist). */
public class Visit {
    private final int id;
    private final LocalDate date;
    private final String nationality;
    private final int partySize;
    private final TravelAgency agency;

    public Visit(int id, LocalDate date, String nationality, int partySize, TravelAgency agency) {
        if (partySize <= 0) throw new ValidationException("Party size must be positive");
        this.id = id;
        this.date = date;
        this.nationality = nationality;
        this.partySize = partySize;
        this.agency = agency;
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getNationality() { return nationality; }
    public int getPartySize() { return partySize; }
    public TravelAgency getAgency() { return agency; }

    @Override public String toString() { return date + " - " + nationality + " (" + partySize + ")"; }
}
