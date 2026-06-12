package smartlib.functional;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collector;
import java.time.LocalDate;
import java.util.EnumMap;
import smartlib.domain.Loan;
import smartlib.domain.MembershipType;

/**
 * A custom Collector that accumulates Loan objects into a LoanSummary record containing:
 * - total count
 * - total outstanding fines
 * - the most recent loan date
 * - a breakdown map: MembershipType -> count
 */
public class LoanSummaryCollector implements Collector<Loan, LoanSummaryCollector.Accumulator, LoanSummary> {

    public static class Accumulator {
        int count = 0;
        double totalFines = 0.0;
        LocalDate latestDate = LocalDate.MIN;
        Map<MembershipType, Long> breakdown = new EnumMap<>(MembershipType.class);
    }

    @Override
    public Supplier<Accumulator> supplier() {
        return Accumulator::new;
    }

    @Override
    public BiConsumer<Accumulator, Loan> accumulator() {
        return (acc, loan) -> {
            acc.count++;
            // Assuming fine is $0.5 per overdue day
            acc.totalFines += loan.getDaysOverdue() * 0.5;
            if (loan.getLoanDate().isAfter(acc.latestDate)) {
                acc.latestDate = loan.getLoanDate();
            }
            MembershipType type = loan.getMember().getMembershipType();
            acc.breakdown.merge(type, 1L, Long::sum);
        };
    }

    @Override
    public BinaryOperator<Accumulator> combiner() {
        return (acc1, acc2) -> {
            Accumulator combined = new Accumulator();
            combined.count = acc1.count + acc2.count;
            combined.totalFines = acc1.totalFines + acc2.totalFines;
            combined.latestDate = acc1.latestDate.isAfter(acc2.latestDate) ? acc1.latestDate : acc2.latestDate;
            // Merge breakdown maps
            Map<MembershipType, Long> merged = new EnumMap<>(MembershipType.class);
            for (MembershipType t : MembershipType.values()) {
                long v1 = acc1.breakdown.getOrDefault(t, 0L);
                long v2 = acc2.breakdown.getOrDefault(t, 0L);
                merged.put(t, v1 + v2);
            }
            combined.breakdown = merged;
            return combined;
        };
    }

    @Override
    public Function<Accumulator, LoanSummary> finisher() {
        return acc -> new LoanSummary(acc.count, acc.totalFines, acc.latestDate, acc.breakdown);
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of(Characteristics.UNORDERED);
    }
}

// LoanSummary record (as per the description)
record LoanSummary(int totalCount, double totalOutstandingFines, LocalDate mostRecentLoanDate,
                   Map<MembershipType, Long> membershipBreakdown) {
}