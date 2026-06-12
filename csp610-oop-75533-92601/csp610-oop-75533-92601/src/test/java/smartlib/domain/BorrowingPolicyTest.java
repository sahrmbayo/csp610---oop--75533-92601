package smartlib.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BorrowingPolicyTest {

    @Test
    void standardPolicyShouldAllowThreeBooksForFourteenDays() {
        BorrowingPolicy policy = new StandardPolicy();

        assertEquals(3, policy.maxBorrowLimit());
        assertEquals(14, policy.loanDurationDays());
        assertEquals(0.50, policy.dailyFineRate());
    }

    @Test
    void premiumPolicyShouldAllowTenBooksForTwentyEightDays() {
        BorrowingPolicy policy = new PremiumPolicy();

        assertEquals(10, policy.maxBorrowLimit());
        assertEquals(28, policy.loanDurationDays());
        assertEquals(0.50, policy.dailyFineRate());
    }

    @Test
    void studentPolicyShouldAllowFiveBooksForTwentyOneDays() {
        BorrowingPolicy policy = new StudentPolicy();

        assertEquals(5, policy.maxBorrowLimit());
        assertEquals(21, policy.loanDurationDays());
        assertEquals(0.50, policy.dailyFineRate());
    }
}