package smartlib.repository;

import smartlib.domain.Fine;
import java.util.List;
import java.util.Optional;

public interface FineRepository {
    void save(Fine fine);
    Optional<Fine> findById(String fineId);
    List<Fine> findByMemberId(String memberId);
    List<Fine> findUnpaidByMemberId(String memberId);
}