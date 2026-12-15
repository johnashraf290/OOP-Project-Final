package com.semiramis.tui;

/** The user backed out of a choice: the current action stops quietly. */
class CancelledException extends RuntimeException {
    CancelledException() { super("cancelled"); }
}
