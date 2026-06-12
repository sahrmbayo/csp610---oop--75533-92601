package smartlib.policy;

import smartlib.domain.BorrowingPolicy;
import smartlib.domain.MembershipType;

public class BorrowingPolicyFactory {
    public static BorrowingPolicy forMembershipType(MembershipType type) {
        return switch (type) {
            case STANDARD -> new StandardBorrowingPolicy();
            case PREMIUM  -> new PremiumBorrowingPolicy();
            case STUDENT  -> new StudentBorrowingPolicy();
        };
    }
}
