package com.semiramis;

import static org.junit.jupiter.api.Assertions.*;

import com.semiramis.exception.InvalidPaymentException;
import com.semiramis.exception.InvalidStateTransitionException;
import com.semiramis.exception.ValidationException;
import com.semiramis.model.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class OrderAndPaymentTest {

    private CustomizedOrder newOrder() {
        return new CustomizedOrder(1, "KHALED & DINA", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10),
                OrderStatus.INGOT_CASTING, TestData.vip());
    }

    @Test void orderWalksThroughEveryStageInOrder() {
        CustomizedOrder o = newOrder();
        o.assign(TestData.goldsmith());
        o.advance(); assertEquals(OrderStatus.GOLDSMITHING, o.getStatus());
        o.advance(); assertEquals(OrderStatus.HALLMARKING, o.getStatus());
        o.advance(); assertEquals(OrderStatus.READY, o.getStatus());
    }

    @Test void readyOrderCannotAdvanceFurther() {
        CustomizedOrder o = newOrder();
        o.assign(TestData.goldsmith());
        o.advance(); o.advance(); o.advance();
        assertThrows(InvalidStateTransitionException.class, o::advance);
    }

    @Test void orderCannotAdvanceWithoutACraftsman() {
        assertThrows(ValidationException.class, () -> newOrder().advance());
    }

    @Test void onlyGoldsmithsCanBeAssigned() {
        assertThrows(ValidationException.class, () -> newOrder().assign(TestData.cashier()));
    }

    @Test void advanceReturnsTheNewStage() {
        CustomizedOrder o = newOrder();
        o.assign(TestData.goldsmith());
        assertEquals("Goldsmithing", o.advance());
    }

    @Test void unknownStageIsRejected() {
        assertThrows(ValidationException.class, () -> OrderStatus.next("Polishing"));
    }

    @Test void dueDateCannotPrecedeOrderDate() {
        assertThrows(ValidationException.class, () -> new CustomizedOrder(1, "x", LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 1), OrderStatus.INGOT_CASTING, TestData.vip()));
    }

    @Test void overdueOnlyWhileNotReady() {
        CustomizedOrder o = newOrder();
        assertTrue(o.isOverdue(LocalDate.of(2026, 12, 11)));
        assertFalse(o.isOverdue(LocalDate.of(2026, 12, 9)));
    }

    @Test void wireTransfersHaveAMinimum() {
        assertThrows(InvalidPaymentException.class,
                () -> PaymentMethod.fromLabel("Wire Transfer").validate(Money.egp("1000")));
        PaymentMethod.fromLabel("Wire Transfer").validate(Money.egp("5000"));
    }

    @Test void cardsHaveAPerTransactionLimit() {
        assertThrows(InvalidPaymentException.class,
                () -> PaymentMethod.fromLabel("Visa").validate(Money.egp("500000.01")));
    }

    @Test void unknownPaymentMethodIsRejected() {
        assertThrows(InvalidPaymentException.class, () -> PaymentMethod.fromLabel("Bitcoin"));
    }

    @Test void drawerVarianceIsCountedMinusExpected() {
        CashDrawerCount c = new CashDrawerCount(1, Money.egp("48250"), Money.egp("48300"));
        assertEquals(Money.egp("-50.00"), c.variance());
        assertFalse(c.isBalanced());
    }
}
