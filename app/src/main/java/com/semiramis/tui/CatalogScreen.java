package com.semiramis.tui;

import com.semiramis.model.JewelryItem;
import com.semiramis.model.Metal;
import com.semiramis.model.Product;

/** Read-only view of the catalog, tagged jewelry stock and today's metal rates. */
final class CatalogScreen extends MenuScreen {

    CatalogScreen(AppContext ctx, Console console) { super(ctx, console); }

    @Override public String title() { return "Catalog & stock"; }

    @Override protected String[] options() {
        return new String[] { "Catalog products", "Tagged jewelry stock", "Metal rates" };
    }

    @Override protected void handle(int choice) {
        switch (choice) {
            case 1:
                products();
                break;
            case 2:
                jewelry();
                break;
            case 3:
                metals();
                break;
            default:
                break;
        }
    }

    private void products() {
        TextTable t = new TextTable(new String[] { "SKU", "Name", "Category", "Priced by", "Base price" });
        for (Product p : ctx.products.findAll()) {
            t.addRow(new String[] { p.getSku(), p.getName(), p.getCategory(),
                    p.soldByWeight() ? "Weight" : "Fixed price", p.getBasePrice().toPlainString() });
        }
        t.print(console);
    }

    private void jewelry() {
        TextTable t = new TextTable(new String[] { "Tag", "Product", "Metal", "Gross g", "Net metal g", "Stones", "Status" });
        for (JewelryItem i : ctx.jewelry.findAll()) {
            t.addRow(new String[] { i.getTagNo(), i.getProduct().getName(), i.getMetal().toString(),
                    i.getGrossWeight().toPlainString(), i.netMetalWeight().toPlainString(),
                    String.valueOf(i.getStones().size()), i.getStatus() });
        }
        t.print(console);
    }

    private void metals() {
        TextTable t = new TextTable(new String[] { "Metal", "Purity", "Sell / g", "Buy-back / g", "Effective" });
        for (Metal m : ctx.metals.findAll()) {
            t.addRow(new String[] { m.getName(), m.getPurityGrade(), m.getSellPerGram().toPlainString(),
                    m.getBuyPerGram().toPlainString(), m.getEffectiveDate().toString() });
        }
        t.print(console);
    }
}
