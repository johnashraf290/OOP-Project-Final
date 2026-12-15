package com.semiramis.tui;

/**
 * Abstract parent of the screens that show a small numbered menu in a loop.
 * The loop is written once here; each child only says which options it has and what each one does.
 */
abstract class MenuScreen implements Screen {
    protected final AppContext ctx;
    protected final Console console;

    protected MenuScreen(AppContext ctx, Console console) {
        this.ctx = ctx;
        this.console = console;
    }

    /** The menu lines, shown as 1, 2, 3 ... */
    protected abstract String[] options();

    /** Do what option number {@code choice} (1..n) means. */
    protected abstract void handle(int choice);

    /** Printed above the menu every time. Children may override it. */
    protected void beforeMenu() { }

    /** The text of the 0 line. Children may override it. */
    protected String backLabel() { return "Back"; }

    @Override public void open() {
        while (true) {
            console.heading(title());
            beforeMenu();
            int choice = console.menu(title(), options(), backLabel());
            if (choice == 0) return;
            try {
                handle(choice);                  // polymorphism: the child's version runs
            } catch (InputClosedException e) {
                throw e;                         // the keyboard is gone: let TuiApp close the program
            } catch (RuntimeException e) {
                console.report(e);               // a friendly message instead of a crash
            }
        }
    }
}
