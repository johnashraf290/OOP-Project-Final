package com.semiramis;

import static org.junit.jupiter.api.Assertions.*;

import com.semiramis.exception.InvalidPaymentException;
import com.semiramis.exception.ItemNotAvailableException;
import com.semiramis.exception.ValidationException;
import com.semiramis.model.*;
import com.semiramis.service.SaleService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SaleServiceTest {

    @Test void vipGetsTenPercentOffAndGrandTotalIsDerived() {
        TestData.FakeStore store = new TestData.FakeStore();
        SaleService svc = store.service();
        Sale sale = svc.startSale(TestData.cashier(), TestData.vip(), null);
        svc.addProductLine(sale, "PP-SCRL-006", 2);                       // 2 x 400 = 800
        assertEquals(Money.egp("800.00"), sale.subtotal());
        assertEquals(Money.egp("80.00"), sale.getDiscount());
        assertEquals(Money.egp("720.00"), sale.grandTotal());
    }

    @Test void discountsDoNotStack() {
        Visit group = new Visit(1, java.time.LocalDate.now(), "Italian", 30, null);   // 5% group rule
        TestData.FakeStore store = new TestData.FakeStore();
        SaleService svc = store.service();
        Sale sale = svc.startSale(TestData.cashier(), TestData.vip(), group);          // VIP 10% also applies
        svc.addProductLine(sale, "PP-SCRL-006", 2);
        assertEquals(Money.egp("80.00"), sale.getDiscount());                           // best one only
    }

    @Test void foreignCurrencyPaymentSettlesInvoiceUsingFrozenRate() {
        TestData.FakeStore store = new TestData.FakeStore();
        SaleService svc = store.service();
        Sale sale = svc.startSale(TestData.cashier(), TestData.vip(), null);
        svc.addProductLine(sale, "PP-SCRL-006", 2);
        Payment p = svc.pay(sale, "Cash", "USD", new BigDecimal("14.84"));             // 14.84 x 48.5 = 719.74
        assertEquals(Money.egp("719.74"), p.amountInEgp());
        assertTrue(sale.isSettled());
        svc.checkout(sale);
        assertEquals(1, store.savedSales.size());
    }

    @Test void cannotCheckOutAnUnpaidInvoice() {
        TestData.FakeStore store = new TestData.FakeStore();
        SaleService svc = store.service();
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        svc.addProductLine(sale, "PP-SCRL-006", 1);
        assertThrows(InvalidPaymentException.class, () -> svc.checkout(sale));
        assertTrue(store.savedSales.isEmpty());
    }

    @Test void overpaymentIsRejected() {
        TestData.FakeStore store = new TestData.FakeStore();
        SaleService svc = store.service();
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        svc.addProductLine(sale, "PP-SCRL-006", 1);                                    // 400 EGP
        assertThrows(InvalidPaymentException.class, () -> svc.pay(sale, "Cash", "USD", new BigDecimal("20")));
    }

    @Test void paymentBeforeAnyLineIsRejected() {
        SaleService svc = new TestData.FakeStore().service();
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        assertThrows(InvalidPaymentException.class, () -> svc.pay(sale, "Cash", "EGP", BigDecimal.TEN));
    }

    @Test void jewelryIsSoldOnlyOnce() {
        TestData.FakeStore store = new TestData.FakeStore();
        SaleService svc = store.service();
        Sale first = svc.startSale(TestData.cashier(), null, null);
        svc.addJewelryLine(first, "TAG-0001");
        assertEquals(Money.egp("26906.88"), first.grandTotal());
        svc.pay(first, "Cash", "EGP", new BigDecimal("26906.88"));
        svc.checkout(first);
        Sale second = svc.startSale(TestData.cashier(), null, null);
        assertThrows(ItemNotAvailableException.class, () -> svc.addJewelryLine(second, "TAG-0001"));
    }

    @Test void sameTagCannotBeAddedTwiceToOneInvoice() {
        SaleService svc = new TestData.FakeStore().service();
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        svc.addJewelryLine(sale, "TAG-0001");
        assertThrows(ItemNotAvailableException.class, () -> svc.addJewelryLine(sale, "TAG-0001"));
    }

    @Test void weightPricedProductCannotBeSoldBySku() {
        SaleService svc = new TestData.FakeStore().service();
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        assertThrows(ValidationException.class, () -> svc.addProductLine(sale, "GJ-RING-001", 1));
    }

    @Test void walkInSalesNeedNoCustomerOrVisit() {
        SaleService svc = new TestData.FakeStore().service();
        Sale sale = svc.startSale(TestData.cashier(), null, null);
        svc.addProductLine(sale, "PP-SCRL-006", 1);
        assertEquals(Money.zeroEgp(), sale.getDiscount());
        assertEquals(Money.zeroEgp(), sale.agencyCommission());
    }

    @Test void agencyEarnsCommissionOnTheGrandTotal() {
        TravelAgency agency = new TravelAgency(1, "Nile Dreams", "Hany", new BigDecimal("8.00"));
        Visit visit = new Visit(1, java.time.LocalDate.now(), "German", 10, agency);
        SaleService svc = new TestData.FakeStore().service();
        Sale sale = svc.startSale(TestData.cashier(), null, visit);
        svc.addProductLine(sale, "PP-SCRL-006", 2);                                    // 800 x 8% = 64
        assertEquals(Money.egp("64.00"), sale.agencyCommission());
    }
}
