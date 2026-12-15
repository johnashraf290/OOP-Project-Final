package com.semiramis.tui;

/**
 * One entry of the main menu. The main menu only knows this interface, so adding a screen
 * means adding a class, not editing a switch (polymorphism).
 */
interface Screen {
    /** The text shown in the main menu. */
    String title();

    /** Runs the screen until the user chooses Back. */
    void open();
}
