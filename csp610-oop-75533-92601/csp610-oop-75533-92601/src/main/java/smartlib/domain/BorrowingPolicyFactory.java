package smartlib.domain;

public class BorrowingPolicyFactory {

    public static BorrowingPolicy getPolicy(MembershipType membershipType) {
        return switch (membershipType) {
            case STANDARD -> new StandardPolicy();
            case PREMIUM -> new PremiumPolicy();
            case STUDENT -> new StudentPolicy();
        };
    }
}