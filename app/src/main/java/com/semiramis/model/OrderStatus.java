package com.semiramis.model;

import com.semiramis.exception.InvalidStateTransitionException;
import com.semiramis.exception.ValidationException;

/** The workshop stages of a customized order, in order. Only static members: no objects are needed. */
public final class OrderStatus {
    public static final String INGOT_CASTING = "Ingot Casting";
    public static final String GOLDSMITHING = "Goldsmithing";
    public static final String HALLMARKING = "Hallmarking";
    public static final String READY = "Ready";
    public static final String[] STAGES = { INGOT_CASTING, GOLDSMITHING, HALLMARKING, READY };

    private OrderStatus() { }      // private constructor: nobody can create an OrderStatus object

    /** Position of a stage inside STAGES, or -1 when unknown. */
    public static int indexOf(String stage) {
        for (int i = 0; i < STAGES.length; i++) {
            if (STAGES[i].equalsIgnoreCase(stage)) return i;
        }
        return -1;
    }

    /** The stage that comes after the given one. Ready has no next stage. */
    public static String next(String stage) {
        int i = indexOf(stage);
        if (i == -1) throw new ValidationException("Unknown order status: " + stage);
        if (i == STAGES.length - 1)
            throw new InvalidStateTransitionException("The order is already Ready - there is no next stage");
        return STAGES[i + 1];
    }

    public static boolean isFinal(String stage) { return READY.equalsIgnoreCase(stage); }

    /** Returns the official spelling, or throws if the text is not a stage. */
    public static String check(String stage) {
        int i = indexOf(stage);
        if (i == -1) throw new ValidationException("Unknown order status: " + stage);
        return STAGES[i];
    }
}
