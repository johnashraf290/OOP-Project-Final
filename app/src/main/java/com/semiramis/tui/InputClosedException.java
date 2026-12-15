package com.semiramis.tui;

/** Thrown when the keyboard input ends (Ctrl+Z / Ctrl+D): the application closes cleanly. */
class InputClosedException extends RuntimeException {
    InputClosedException() { super("input closed"); }
}
