package smartlib.functional;

import smartlib.domain.Loan;
import smartlib.domain.MembershipType;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

/**
 * Custom collector that accumulates Loan objects into a LoanSummary.
 */
public class LoanSummaryCollector
        implements Collector<Loan, LoanSummaryCollector.Accumulator, LoanSummary> {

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

            acc.totalFines += loan.member().outstandingFine();

            if (loan.loanDate().isAfter(acc.latestDate)) {
                acc.latestDate = loan.loanDate();
            }

            MembershipType type = loan.member().membershipType();

            acc.breakdown.merge(type, 1L, Long::sum);
        };
    }

    @Override
    public BinaryOperator<Accumulator> combiner() {
        return (acc1, acc2) -> {
            acc1.count += acc2.count;
            acc1.totalFines += acc2.totalFines;

            if (acc2.latestDate.isAfter(acc1.latestDate)) {
                acc1.latestDate = acc2.latestDate;
            }

            acc2.breakdown.forEach((type, count) ->
                    acc1.breakdown.merge(type, count, Long::sum)
            );

            return acc1;
        };
    }

    @Override
    public Function<Accumulator, LoanSummary> finisher() {
        return acc -> new LoanSummary(
                acc.count,
                acc.totalFines,
                acc.latestDate,
                Map.copyOf(acc.breakdown)
        );
    }

    @Override
    public Set<Characteristics> characteristics() {
        return Set.of(Characteristics.UNORDERED);
    }
}