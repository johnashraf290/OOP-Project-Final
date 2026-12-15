package com.semiramis;

import static org.junit.jupiter.api.Assertions.*;

import com.semiramis.exception.ValidationException;
import com.semiramis.model.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyAndPricingTest {

    @Test void moneyRoundsToTwoDecimalsAndAdds() {
        Money m = Money.egp("10.005").plus(Money.egp("0.10"));
        assertEquals(Money.egp("10.11"), m);
    }

    @Test void moneyRefusesToMixCurrencies() {
        assertThrows(ValidationException.class, () -> Money.egp("1").plus(Money.of("1", "USD")));
    }

    @Test void netWeightSubtractsStones() {            // 6.250 - (0.45 ct x 0.2 g) = 6.160
        assertEquals(0, new BigDecimal("6.160").compareTo(TestData.ring().netMetalWeight()));
    }

    @Test void jewelryPriceIsWeightTimesRatePlusMakingCharge() {
        LinePricing q = TestData.goldRingProduct().quote(new BigDecimal("6.16"), TestData.GOLD_18K);
        assertEquals(0, new BigDecimal("3900").compareTo(q.getAppliedRate()));
        assertEquals(0, new BigDecimal("2882.88").compareTo(q.getMakingCharge()));   // 12% of 24,024
        SaleLine line = new SaleLine(TestData.goldRingProduct(), "TAG-0001", 1, q);
        assertEquals(Money.egp("26906.88"), line.lineTotal());
    }

    @Test void fixedPriceProductIgnoresWeightAndMetal() {
        LinePricing q = TestData.papyrus().quote(null, null);              // 350 + 50
        assertEquals(0, new BigDecimal("400").compareTo(q.getMakingCharge()));
        assertEquals(Money.egp("800.00"), new SaleLine(TestData.papyrus(), null, 2, q).lineTotal());
    }

    @Test void jewelryNeedsAMetal() {
        assertThrows(ValidationException.class, () -> TestData.goldRingProduct().quote(BigDecimal.ONE, null));
    }

    @Test void factoryBuildsTheRightSubclass() {
        assertTrue(TestData.goldRingProduct() instanceof JewelryProduct);
        assertTrue(TestData.papyrus() instanceof FixedPriceProduct);
    }

    @Test void copyConstructorKeepsEverythingButTheRate() {
        Metal copy = new Metal(TestData.GOLD_18K);
        assertNotSame(TestData.GOLD_18K, copy);
        assertEquals(TestData.GOLD_18K.getSellPerGram(), copy.getSellPerGram());
        assertTrue(copy.sameStandard(TestData.GOLD_18K));
    }

    @Test void employeeChainUsesRecursion() {
        Employee boss = new Employee(1, "Mona", "Adel", "1", Employee.MANAGER, new BigDecimal("20000"), null);
        Employee lead = new Employee(2, "Ahmed", "Saad", "2", Employee.GOLDSMITH, new BigDecimal("15000"), boss);
        Employee junior = new Employee(3, "Sara", "Ali", "3", Employee.GOLDSMITH, new BigDecimal("9000"), lead);
        assertEquals(2, junior.levelsFromTop());
        assertEquals(0, boss.levelsFromTop());
        assertEquals("Sara Ali > Ahmed Saad > Mona Adel", junior.chainOfCommand());
    }

    @Test void unknownTypesAreRejected() {
        assertThrows(ValidationException.class, () -> Customer.checkType("Alien"));
        assertEquals(Customer.VIP, Customer.checkType("vip"));
    }

    @Test void tourists_needAPassport() {
        assertThrows(ValidationException.class,
                () -> new Customer(9, "A", "B", Customer.TOURIST, "X", null, null));
    }
}
