package ch.kapselkreis.repo;

import ch.kapselkreis.domain.Subscription;
import ch.kapselkreis.domain.SubscriptionStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByAccessCode(String accessCode);
    boolean existsByPlanId(Long planId);
    boolean existsByCoffeeId(Long coffeeId);
    long countByStatus(SubscriptionStatus status);

    @Query("select coalesce(sum(s.deliveredCapsules), 0) from Subscription s")
    long sumDelivered();

    @Query("select coalesce(sum(s.returnedCapsules), 0) from Subscription s")
    long sumReturned();
}
