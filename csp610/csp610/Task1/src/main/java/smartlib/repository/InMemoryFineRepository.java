package smartlib.repository;

import smartlib.domain.Fine;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;
import java.util.List;

public class InMemoryFineRepository implements FineRepository {
    private final Map<String, Fine> store = new ConcurrentHashMap<>();

    @Override
    public void save(Fine fine) {
        store.put(fine.getFineID(), fine);
    }

    @Override
    public Optional<Fine> findById(String fineId) {
        return Optional.ofNullable(store.get(fineId));
    }

    @Override
    public List<Fine> findByMemberId(String memberId) {
        return store.values().stream()
                .filter(f -> f.getLoan().getMember().getMemberID().equals(memberId))
                .toList();
    }

    @Override
    public List<Fine> findUnpaidByMemberId(String memberId) {
        return store.values().stream()
                .filter(f -> f.getLoan().getMember().getMemberID().equals(memberId) && !f.isPaid())
                .toList();
    }
}
    