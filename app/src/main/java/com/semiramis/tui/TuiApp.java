package com.semiramis.tui;

/**
 * Entry point of the text (terminal) user interface. Builds the shared context and the screens,
 * then shows the main menu until the user chooses Exit.
 */
public final class TuiApp {
    private final Console console = new Console();
    private final RatesBoard board;
    private final Screen[] screens;            // array of objects: each element is a different class

    private TuiApp() {
        AppContext ctx = new AppContext();
        board = new RatesBoard(ctx);
        RatesScreen rates = new RatesScreen(ctx, console, board);
        screens = new Screen[] {
                new SalesScreen(ctx, console),
                new DashboardScreen(ctx, console, rates),
                new CatalogScreen(ctx, console),
                new CustomersScreen(ctx, console),
                new OrdersScreen(ctx, console),
                new ReportsScreen(ctx, console),
                rates
        };
    }

    private void run() {
        console.println(console.bold("Semiramis 1 - POS & Workshop"));
        String[] titles = new String[screens.length];
        for (int i = 0; i < screens.length; i++) titles[i] = screens[i].title();
        try {
            while (true) {
                console.heading("Main menu");
                console.println(board.statusLine(console));
                int choice = console.menu("Where to?", titles, "Exit");
                if (choice == 0) break;
                try {
                    screens[choice - 1].open();          // polymorphic: each screen runs itself
                } catch (InputClosedException e) {
                    throw e;
                } catch (RuntimeException e) {
                    console.report(e);
                }
            }
        } catch (InputClosedException e) {
            console.println();
        } finally {
            board.stopLive();                            // always stop the rate thread
        }
        console.println("Goodbye.");
    }

    public static void main(String[] args) { new TuiApp().run(); }
}
