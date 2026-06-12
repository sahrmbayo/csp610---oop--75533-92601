package smartlib.patterns.creational;

import smartlib.domain.Member;
import smartlib.domain.MembershipType;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;


public final class MemberBuilder {

    // ── Mandatory ──────────────────────────────────────────────────────────
    private final String memberID;
    private final String name;
    private final String email;

    // ── Optional with defaults ─────────────────────────────────────────────
    private String         phone          = "";
    private MembershipType membershipType = MembershipType.STANDARD;
    private LocalDate      joinDate       = LocalDate.now();

    public MemberBuilder(String memberID, String name, String email) {
        this.memberID = Objects.requireNonNull(memberID, "memberID required");
        this.name     = Objects.requireNonNull(name,     "name required");
        this.email    = Objects.requireNonNull(email,    "email required");
    }

    public static MemberBuilder withAutoId(String name, String email) {
        return new MemberBuilder(UUID.randomUUID().toString(), name, email);
    }

    public MemberBuilder phone(String phone) {
        this.phone = (phone == null) ? "" : phone;
        return this;
    }

    public MemberBuilder membershipType(MembershipType type) {
        this.membershipType = Objects.requireNonNull(type,
                "MembershipType must not be null");
        return this;
    }

    public MemberBuilder joinDate(LocalDate date) {
        this.joinDate = Objects.requireNonNull(date, "Join date must not be null");
        return this;
    }

    public Member build() {
        if (!email.contains("@"))
            throw new IllegalStateException(
                    "Invalid email address: '" + email + "'");
        return new Member(memberID, name, email, phone, membershipType, joinDate);
    }
}
