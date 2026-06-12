package smartlib.functional;

import smartlib.domain.MembershipType;

import java.time.LocalDate;
import java.util.Map;

public record LoanSummary(
        int totalCount,
        double totalOutstandingFines,
        LocalDate mostRecentLoanDate,
        Map<MembershipType, Long> breakdown
) {
}