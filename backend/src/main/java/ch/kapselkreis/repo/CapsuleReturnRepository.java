package ch.kapselkreis.repo;

import ch.kapselkreis.domain.CapsuleReturn;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CapsuleReturnRepository extends JpaRepository<CapsuleReturn, Long> {
    List<CapsuleReturn> findBySubscriptionIdOrderByIdDesc(Long subscriptionId);
    void deleteBySubscriptionId(Long subscriptionId);
}
